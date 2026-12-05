package int221.integratedBackend.repositories;

import int221.integratedBackend.entities.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    @Query("SELECT o FROM Order o WHERE o.buyer.id = :buyerId")
    Page<Order> findByBuyerId(@Param("buyerId") Long buyerId, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.seller.id = :sellerId")
    Page<Order> findBySellerId(@Param("sellerId") Long sellerId, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.id = :orderId AND o.seller.id = :sellerId")
    Order findByIdAndSellerId(@Param("orderId") Long orderId, @Param("sellerId") Long sellerId);
}