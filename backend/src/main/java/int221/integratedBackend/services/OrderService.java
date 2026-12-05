package int221.integratedBackend.services;

import int221.integratedBackend.dtos.request.CreateOrderRequest;
import int221.integratedBackend.dtos.response.*;
import int221.integratedBackend.entities.Order;
import int221.integratedBackend.entities.OrderItem;
import int221.integratedBackend.entities.SaleItem;
import int221.integratedBackend.entities.Users;
import int221.integratedBackend.enums.OrderStatus;
import int221.integratedBackend.enums.UserStatus;
import int221.integratedBackend.exceptions.*;
import int221.integratedBackend.repositories.OrderRepository;
import int221.integratedBackend.repositories.SaleItemRepository;
import int221.integratedBackend.repositories.UsersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UsersRepository usersRepository;
    private final SaleItemRepository saleItemRepository;
    private final ModelMapper modelMapper;

    public OrderResponse getOrderById(Long tokenUserId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (!order.getBuyer().getId().equals(tokenUserId) && !order.getSeller().getId().equals(tokenUserId)) {
            throw new UnauthorizedException("User id not an owner (seller/buyer) of the order");
        }
        
        return modelMapper.map(order, OrderResponse.class);
    }

    @Transactional
    public OrderResponse placeOrder(Long buyerIdFromToken, CreateOrderRequest request) {
        if (!buyerIdFromToken.equals(request.getBuyerId())) {
            throw new UnauthorizedException("Buyer ID in token does not match");
        }

        Users buyer = usersRepository.findById(request.getBuyerId())
                .orElseThrow(() -> new NotFoundException("Buyer not found"));
        if (buyer.getIsActive() != UserStatus.ACTIVE) {
            throw new ForbiddenException("Buyer is not active");
        }

        if (request.getOrderItems() == null || request.getOrderItems().length == 0) {
            throw new BadRequestException("Order must contain at least one item");
        }

        List<Integer> saleItemIds = List.of(request.getOrderItems()).stream()
                .map(i -> i.getSaleItemId().intValue())
                .collect(Collectors.toList());
        List<SaleItem> saleItems = saleItemRepository.findAllById(saleItemIds);
        if (saleItems.size() != saleItemIds.size()) {
            throw new NotFoundException("One or more sale items not found");
        }
        Map<Integer, SaleItem> idToSaleItem = saleItems.stream()
                .collect(Collectors.toMap(SaleItem::getId, s -> s));

        Map<Long, List<OrderItemResponse>> itemsBySeller = new HashMap<>();
        for (OrderItemResponse itemReq : request.getOrderItems()) {
            SaleItem saleItem = idToSaleItem.get(itemReq.getSaleItemId().intValue());
            if (saleItem == null) {
                throw new NotFoundException("Sale item not found");
            }
            
            Long sellerId = saleItem.getSeller().getId();
            itemsBySeller.computeIfAbsent(sellerId, k -> new ArrayList<>()).add(itemReq);
        }
        List<Order> createdOrders = new ArrayList<>();
        
        for (Map.Entry<Long, List<OrderItemResponse>> entry : itemsBySeller.entrySet()) {
            Long sellerId = entry.getKey();
            List<OrderItemResponse> sellerItems = entry.getValue();
            
            Users seller = usersRepository.findById(sellerId)
                    .orElseThrow(() -> new NotFoundException("Seller not found"));
            if (seller.getIsActive() != UserStatus.ACTIVE) {
                throw new ForbiddenException("Seller is not active");
            }

            Order order = new Order();
            order.setBuyer(buyer);
            order.setSeller(seller);
            order.setShippingAddress(request.getShippingAddress());
            order.setOrderNote(request.getOrderNote());
            order.setOrderStatus(OrderStatus.COMPLETED);

            int itemNo = 1;
            boolean hasAnyInsufficientStock = false;

            for (OrderItemResponse itemReq : sellerItems) {
                SaleItem saleItem = idToSaleItem.get(itemReq.getSaleItemId().intValue());
                if (saleItem.getQuantity() < itemReq.getQuantity()) {
                    hasAnyInsufficientStock = true;
                    break;
                }
            }

            for (OrderItemResponse itemReq : sellerItems) {
                SaleItem saleItem = idToSaleItem.get(itemReq.getSaleItemId().intValue());
                
                OrderItem item = new OrderItem();
                item.setSaleItem(saleItem);
                item.setNo(itemNo++);
                item.setPrice(saleItem.getPrice() != null ? saleItem.getPrice().doubleValue() : null);
                item.setQuantity(itemReq.getQuantity());
                item.setDescription(saleItem.getDescription());

                if (!hasAnyInsufficientStock) {
                    saleItem.setQuantity(saleItem.getQuantity() - itemReq.getQuantity());
                }
                
                order.addItem(item);
            }

            if (hasAnyInsufficientStock) {
                order.setOrderStatus(OrderStatus.CANCELLED);
            } else {
                order.setOrderStatus(OrderStatus.COMPLETED);
            }

            orderRepository.save(order);
            createdOrders.add(order);
        }

        return modelMapper.map(createdOrders.get(0), OrderResponse.class);
    }

    public OrderUserBuyerResponse<OrderResponse> getAllBuyerOrders(Long tokenUserId, Long buyerId, Pageable pageable) {
        if (tokenUserId == null) {
            throw new UnauthorizedException("Invalid token");
        }

        if (!tokenUserId.equals(buyerId)) {
            throw new UnauthorizedException("User can only access their own orders");
        }

        usersRepository.findById(buyerId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Page<Order> orders = orderRepository.findByBuyerId(buyerId, pageable);

        return OrderUserBuyerResponse.<OrderResponse>builder()
                .content(orders.getContent().stream()
                        .map(order -> modelMapper.map(order, OrderResponse.class))
                        .collect(Collectors.toList()))
                .first(orders.isFirst())
                .last(orders.isLast())
                .totalPages(orders.getTotalPages())
                .totalElements(orders.getTotalElements())
                .size(orders.getSize())
                .sort(pageable.getSort().toString())
                .page(orders.getNumber())
                .build();
    }


    public OrderUserSellerResponse<SellerOrderResponse> getAllSellerOrders(Long tokenUserId, Long sellerId, Pageable pageable) {
        if (tokenUserId == null) {
            throw new UnauthorizedException("Invalid token");
        }

        if (!tokenUserId.equals(sellerId)) {
            throw new UnauthorizedException("User can only access their own orders");
        }

        usersRepository.findById(sellerId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Page<Order> orders = orderRepository.findBySellerId(sellerId, pageable);

        return OrderUserSellerResponse.<SellerOrderResponse>builder()
                .content(orders.getContent().stream()
                        .map(order -> modelMapper.map(order, SellerOrderResponse.class))
                        .collect(Collectors.toList()))
                .first(orders.isFirst())
                .last(orders.isLast())
                .totalPages(orders.getTotalPages())
                .totalElements(orders.getTotalElements())
                .size(orders.getSize())
                .sort(pageable.getSort().toString())
                .page(orders.getNumber())
                .build();
    }

    @Transactional
    public void updateOrderViewStatus(Long sellerId, Long orderId) {
        Order order = orderRepository.findByIdAndSellerId(orderId, sellerId);
        if (order == null) {
            throw new NotFoundException("Order not found or you don't have permission to update this order");
        }
        
        order.setOrderView(true);
        orderRepository.save(order);
    }
}


