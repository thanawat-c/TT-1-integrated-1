package int221.integratedBackend.repositories;

import int221.integratedBackend.entities.SaleItemImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SaleItemImageRepository extends JpaRepository<SaleItemImage, Integer> {
    
    List<SaleItemImage> findBySaleItemIdOrderByImageViewOrderAsc(Integer saleItemId);
    
    @Query("SELECT COUNT(i) FROM SaleItemImage i WHERE i.saleItem.id = :saleItemId")
    long countBySaleItemId(@Param("saleItemId") Integer saleItemId);
    
    Optional<SaleItemImage> findBySaleItemIdAndImageViewOrder(Integer saleItemId, Integer imageViewOrder);
    
    void deleteBySaleItemId(Integer saleItemId);
}
