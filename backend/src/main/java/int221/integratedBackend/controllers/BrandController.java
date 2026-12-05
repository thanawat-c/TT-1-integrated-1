package int221.integratedBackend.controllers;

import int221.integratedBackend.dtos.request.BrandRequest;
import int221.integratedBackend.dtos.response.BrandDetail;
import int221.integratedBackend.dtos.response.BrandList;
import int221.integratedBackend.entities.Brand;
import int221.integratedBackend.services.BrandService;
import int221.integratedBackend.utils.ListMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Brands", description = "Brand API")
@RestController
@RequestMapping("/v1/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;
    private final ListMapper listMapper;
    private final ModelMapper modelMapper;

    @Operation(summary = "Get all brands", description = "Get all brands for seller to select when posting new item")
    @GetMapping
    public ResponseEntity<List<BrandList>> getAllBrands() {
        List<Brand> brands = brandService.getAllBrands();
        List<BrandList> result = listMapper.mapList(brands, BrandList.class);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @Operation(summary = "Get brand by id", description = "Get brand by id")
    @GetMapping("/{id}")
    public ResponseEntity<BrandDetail> getBrandById(@PathVariable Integer id) {
        Brand brand = brandService.getBrandById(id);
        BrandDetail brandDetail = modelMapper.map(brand, BrandDetail.class);
        return ResponseEntity.status(HttpStatus.OK).body(brandDetail);
    }

    @Operation(summary = "Add new brand", description = "Add new brand")
    @PostMapping
    public ResponseEntity<BrandDetail> addBrand(@Valid @RequestBody BrandRequest request) {
        Brand createdBrand = brandService.addBrand(request);
        BrandDetail brandDetail = modelMapper.map(createdBrand, BrandDetail.class);

        return ResponseEntity.status(HttpStatus.CREATED).body(brandDetail);
    }


    @Operation(summary = "Update brand", description = "Update brand")
    @PutMapping ("/{id}")
    public ResponseEntity<BrandDetail> updateBrand(@PathVariable Integer id, @RequestBody BrandRequest request) {
        Brand updatedBrand = brandService.editBrand(id, request);
        BrandDetail brandDetail = modelMapper.map(updatedBrand, BrandDetail.class);

        return ResponseEntity.status(HttpStatus.OK).body(brandDetail);
    }

    @Operation(summary = "Delete brand", description = "Delete brand")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBrand(@PathVariable Integer id) {
        brandService.deleteBrand(id);
        return ResponseEntity.noContent().build();
    }
}
