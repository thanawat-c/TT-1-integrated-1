package int221.integratedBackend.repositories;

import int221.integratedBackend.entities.SaleItem;
import io.swagger.v3.oas.annotations.Hidden;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Hidden
@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Integer>, JpaSpecificationExecutor<SaleItem> {

    List<SaleItem> findAllByOrderByCreatedOnAscIdAsc();

    Page<SaleItem> findBySellerId(Long sellerId, Pageable pageable);


    @Query("select distinct s.storageGb from SaleItem s where s.storageGb is not null order by s.storageGb asc")
    List<Integer> findDistinctStorageGbAsc();

    @Query("SELECT s FROM SaleItem s WHERE s.quantity > 0")
    Page<SaleItem> findAllAvailableSaleItems(Specification<SaleItem> spec, Pageable pageable);

}