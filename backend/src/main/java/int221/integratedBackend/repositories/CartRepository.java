package int221.integratedBackend.repositories;

import int221.integratedBackend.entities.Cart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByBuyerIdAndSellerId(Long buyerId, Long sellerId);

    @EntityGraph(attributePaths = {
            "items",
            "items.saleItem",
            "items.saleItem.brand",
            "items.saleItem.images",
            "seller"
    })
    List<Cart> findAllByBuyerIdOrderByIdAsc(Long buyerId);

    boolean existsByBuyerIdAndSellerId(Long buyerId, Long sellerId);
}
