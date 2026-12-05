package int221.integratedBackend.repositories;

import int221.integratedBackend.entities.Brand;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Hidden
@Repository
public interface BrandRepository extends JpaRepository<Brand, Integer> {
    List<Brand> findAllByOrderByCreatedOnAscIdAsc();
    Brand findByName(String name);
}