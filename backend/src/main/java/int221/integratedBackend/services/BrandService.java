package int221.integratedBackend.services;


import int221.integratedBackend.dtos.request.BrandRequest;
import int221.integratedBackend.dtos.response.PaginationResponse;
import int221.integratedBackend.entities.Brand;
import int221.integratedBackend.exceptions.*;
import int221.integratedBackend.repositories.BrandRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class BrandService {

    private final BrandRepository brandRepository;
    private final ModelMapper modelMapper;

    public List<Brand> getAllBrands() {
        return brandRepository.findAll();
    }

    public Brand getBrandById(Integer id) {
        return brandRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Brand not found with id: " + id)
        );
    }

    public Brand addBrand(BrandRequest request) {
        try {
            Brand existingBrand = brandRepository.findByName(request.getName());
            if (existingBrand != null) {
                throw new BadRequestException("Brand with name " + request.getName() + " already exists.");
            }

            Brand brand = modelMapper.map(request, Brand.class);

            return brandRepository.save(brand);
        } catch (Exception e) {
            throw new CreateFailedException("Create failed: (" + e.getMessage() + ")");
        }
    }

    public Brand editBrand(Integer id, BrandRequest request) {
        try {
            Brand existingBrand = brandRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Brand not found with id: " + id));

            Brand brandWithSameName = brandRepository.findByName(request.getName());
            if (brandWithSameName != null && !brandWithSameName.getId().equals(id)) {
                throw new BadRequestException("Brand with name '" + request.getName() + "' already exists.");
            }

            Boolean isActive = request.getIsActive() != null ? request.getIsActive() : existingBrand.getIsActive();

            modelMapper.map(request, existingBrand);

            existingBrand.setIsActive(isActive);

            return brandRepository.save(existingBrand);
        } catch (Exception e) {
            throw new BadRequestException("Update failed: (" + e.getMessage() + ")");
        }
    }


    public void deleteBrand(Integer id) {
        Brand existingBrand = brandRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Brand not found with id: " + id)
        );

        if (!existingBrand.getSaleItems().isEmpty()) {
            throw new BadRequestException("Cannot delete brand with existing sale items.");
        }

        brandRepository.delete(existingBrand);
    }
}
