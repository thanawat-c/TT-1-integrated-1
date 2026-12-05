package int221.integratedBackend.repositories;

import int221.integratedBackend.entities.CartItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartIdAndSaleItemId(Long cartId, Integer saleItemId);

    @EntityGraph(attributePaths = {
            "cart",
            "cart.seller",
            "cart.buyer",
            "saleItem",
            "saleItem.brand",
            "saleItem.images"
    })
    Optional<CartItem> findByIdAndCartBuyerId(Long id, Long buyerId);
}
