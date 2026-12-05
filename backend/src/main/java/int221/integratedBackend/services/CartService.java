package int221.integratedBackend.services;

import int221.integratedBackend.dtos.request.AddCartItemRequest;
import int221.integratedBackend.dtos.request.UpdateCartItemQuantityRequest;
import int221.integratedBackend.dtos.response.CartItemResponse;
import int221.integratedBackend.dtos.response.CartResponse;
import int221.integratedBackend.dtos.response.CartSellerGroupResponse;
import int221.integratedBackend.entities.Cart;
import int221.integratedBackend.entities.CartItem;
import int221.integratedBackend.entities.SaleItem;
import int221.integratedBackend.entities.Users;
import int221.integratedBackend.enums.UserStatus;
import int221.integratedBackend.enums.UserTypes;
import int221.integratedBackend.exceptions.BadRequestException;
import int221.integratedBackend.exceptions.ForbiddenException;
import int221.integratedBackend.exceptions.NotFoundException;
import int221.integratedBackend.repositories.CartItemRepository;
import int221.integratedBackend.repositories.CartRepository;
import int221.integratedBackend.repositories.SaleItemRepository;
import int221.integratedBackend.repositories.UsersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final SaleItemRepository saleItemRepository;
    private final UsersRepository usersRepository;

    @Transactional
    public CartResponse addItem(Long buyerIdFromToken, AddCartItemRequest request) {
        Users buyer = validateBuyer(buyerIdFromToken);
        SaleItem saleItem = saleItemRepository.findById(request.getSaleItemId())
                .orElseThrow(() -> new NotFoundException("Sale item not found"));

        Users seller = saleItem.getSeller();
        if (seller == null) {
            throw new BadRequestException("Sale item does not have a seller");
        }
        if (seller.getIsActive() != null && seller.getIsActive() != UserStatus.ACTIVE) {
            throw new ForbiddenException("Seller is not active");
        }

        if (saleItem.getQuantity() == null || saleItem.getQuantity() <= 0) {
            throw new BadRequestException("Sale item is out of stock");
        }

        Cart cart = cartRepository.findByBuyerIdAndSellerId(buyer.getId(), seller.getId())
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setBuyer(buyer);
                    newCart.setSeller(seller);
                    return newCart;
                });

        CartItem cartItem = null;
        if (cart.getId() != null) {
            Optional<CartItem> existing = cartItemRepository.findByCartIdAndSaleItemId(cart.getId(), saleItem.getId());
            if (existing.isPresent()) {
                cartItem = existing.get();
            }
        } else {
            cartItem = cart.getItems().stream()
                    .filter(item -> item.getSaleItem().getId().equals(saleItem.getId()))
                    .findFirst()
                    .orElse(null);
        }

        if (cartItem == null) {
            if (request.getQuantity() > saleItem.getQuantity()) {
                throw new BadRequestException("Requested quantity exceeds available stock");
            }
            cartItem = new CartItem();
            cartItem.setSaleItem(saleItem);
            cartItem.setQuantity(request.getQuantity());
            cart.addItem(cartItem);
        } else {
            int updatedQuantity = cartItem.getQuantity() + request.getQuantity();
            if (updatedQuantity > saleItem.getQuantity()) {
                throw new BadRequestException("Requested quantity exceeds available stock");
            }
            cartItem.setQuantity(updatedQuantity);
        }

        cartRepository.save(cart);
        return buildCartResponse(buyer.getId());
    }

    @Transactional
    public CartResponse updateItemQuantity(Long buyerIdFromToken, Long cartItemId, UpdateCartItemQuantityRequest request) {
        Users buyer = validateBuyer(buyerIdFromToken);
        CartItem cartItem = cartItemRepository.findByIdAndCartBuyerId(cartItemId, buyer.getId())
                .orElseThrow(() -> new NotFoundException("Cart item not found"));

        SaleItem saleItem = cartItem.getSaleItem();
        if (request.getQuantity() > saleItem.getQuantity()) {
            throw new BadRequestException("Requested quantity exceeds available stock");
        }

        cartItem.setQuantity(request.getQuantity());
        return buildCartResponse(buyer.getId());
    }

    @Transactional
    public void removeItem(Long buyerIdFromToken, Long cartItemId) {
        Users buyer = validateBuyer(buyerIdFromToken);
        CartItem cartItem = cartItemRepository.findByIdAndCartBuyerId(cartItemId, buyer.getId())
                .orElseThrow(() -> new NotFoundException("Cart item not found"));

        Cart cart = cartItem.getCart();
        cart.removeItem(cartItem);

        if (cart.getItems().isEmpty()) {
            cartRepository.delete(cart);
        }
    }

    @Transactional
    public void clearSellerCart(Long buyerIdFromToken, Long sellerId) {
        Users buyer = validateBuyer(buyerIdFromToken);
        Cart cart = cartRepository.findByBuyerIdAndSellerId(buyer.getId(), sellerId)
                .orElseThrow(() -> new NotFoundException("Cart not found"));
        cartRepository.delete(cart);
    }

    @Transactional
    public void clearCart(Long buyerIdFromToken) {
        Users buyer = validateBuyer(buyerIdFromToken);
        List<Cart> carts = cartRepository.findAllByBuyerIdOrderByIdAsc(buyer.getId());
        cartRepository.deleteAll(carts);
    }

    @Transactional
    public CartResponse getCart(Long buyerIdFromToken) {
        Users buyer = validateBuyer(buyerIdFromToken);
        return buildCartResponse(buyer.getId());
    }

    private CartResponse buildCartResponse(Long buyerId) {
        List<Cart> carts = cartRepository.findAllByBuyerIdOrderByIdAsc(buyerId);
        CartResponse response = new CartResponse();
        response.setBuyerId(buyerId);
        List<CartSellerGroupResponse> sellerGroups = carts.stream()
                .map(this::mapToSellerGroup)
                .collect(Collectors.toList());
        response.setSellers(sellerGroups);
        return response;
    }

    private CartSellerGroupResponse mapToSellerGroup(Cart cart) {
        CartSellerGroupResponse group = new CartSellerGroupResponse();
        group.setCartId(cart.getId());
        group.setSellerId(cart.getSeller().getId());
        group.setSellerNickName(cart.getSeller().getNickName());
        group.setSellerFullName(cart.getSeller().getFullName());
        List<CartItemResponse> items = cart.getItems().stream()
                .sorted(Comparator.comparing(CartItem::getId))
                .map(this::mapToItemResponse)
                .collect(Collectors.toList());
        group.setItems(items);
        return group;
    }

    private CartItemResponse mapToItemResponse(CartItem cartItem) {
        CartItemResponse response = new CartItemResponse();
        response.setCartItemId(cartItem.getId());
        SaleItem saleItem = cartItem.getSaleItem();
        response.setSaleItemId(saleItem.getId());
        response.setModel(saleItem.getModel());
        response.setColor(saleItem.getColor());
        response.setPrice(saleItem.getPrice());
        response.setQuantity(cartItem.getQuantity());
        response.setAvailableQuantity(saleItem.getQuantity());
        response.setRamGb(saleItem.getRamGb());
        response.setStorageGb(saleItem.getStorageGb());
        if (saleItem.getBrand() != null) {
            response.setBrandName(saleItem.getBrand().getName());
        }
        if (saleItem.getImages() != null && !saleItem.getImages().isEmpty()) {
            response.setThumbnailFileName(saleItem.getImages().get(0).getFileName());
        }
        return response;
    }

    private Users validateBuyer(Long buyerIdFromToken) {
        Users buyer = usersRepository.findById(buyerIdFromToken)
                .orElseThrow(() -> new NotFoundException("Buyer not found"));
        if (buyer.getUserType() != UserTypes.BUYER) {
            throw new BadRequestException("Only buyers can use the cart");
        }
        if (buyer.getIsActive() != null && buyer.getIsActive() != UserStatus.ACTIVE) {
            throw new ForbiddenException("Buyer account is not active");
        }
        return buyer;
    }
}
