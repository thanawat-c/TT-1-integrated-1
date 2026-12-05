package int221.integratedBackend.services;

import int221.integratedBackend.dtos.request.*;
import int221.integratedBackend.dtos.response.*;
import int221.integratedBackend.entities.Brand;
import int221.integratedBackend.entities.SaleItem;
import int221.integratedBackend.entities.Users;
import int221.integratedBackend.enums.UserStatus;
import int221.integratedBackend.enums.UserTypes;
import int221.integratedBackend.exceptions.*;
import int221.integratedBackend.repositories.BrandRepository;
import int221.integratedBackend.repositories.SaleItemRepository;
import int221.integratedBackend.repositories.UsersRepository;
import int221.integratedBackend.utils.ListMapper;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SaleItemService {

    private final SaleItemRepository saleItemRepository;
    private final BrandRepository brandRepository;
    private final SaleItemImageService saleItemImageService;
    private final ModelMapper modelMapper;
    private final ListMapper listMapper;
    private final UsersRepository usersRepository;

    public List<Integer> getDistinctStorageSizes() {
        return saleItemRepository.findDistinctStorageGbAsc();
    }

    public List<SaleItem> getAllSaleItems() {
        List<SaleItem> saleItems = saleItemRepository.findAllByOrderByCreatedOnAscIdAsc();

        for (SaleItem saleItem : saleItems) {
            saleItem.setImages(saleItemImageService.getSaleItemImagesEntities(saleItem.getId()));
        }
        
        return saleItems;
    }

    public SaleItem getSaleItemById(Integer id) {
        SaleItem saleItem = saleItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("SaleItem not found for this id :: " + id));

        saleItem.setImages(saleItemImageService.getSaleItemImagesEntities(id));
        
        return saleItem;
    }

    public SaleItem createSaleItem(AddSaleItemRequest request, Long sellerId) {
        Users seller = validateSeller(sellerId);
        System.out.println("request: " + request);
        try {
            if (request.getBrand() == null || request.getBrand().getId() == null) {
                throw new NotFoundException("Brand is required");
            }

            Brand brand = brandRepository.findById(request.getBrand().getId())
                    .orElseThrow(() -> new NotFoundException("Brand not found"));

            SaleItem item = modelMapper.map(request, SaleItem.class);
            item.setBrand(brand);
            item.setSeller(seller);

            if (item.getQuantity() == null || item.getQuantity() < 1) {
                item.setQuantity(1);
            }

            if (item.getImages() != null && !item.getImages().isEmpty()) {
                item.getImages().clear();
            }

            SaleItem savedItem = saleItemRepository.save(item);

            if (request.getImages() != null && !request.getImages().isEmpty()) {
                saleItemImageService.createImagesForSaleItem(savedItem, request.getImages());
            }

            return savedItem;
        } catch (Exception e) {
            throw new CreateFailedException("Create failed: (" + e.getMessage() + ")");
        }
    }


    public SaleItem editSaleItem(Integer id, EditSaleItemRequest request, Long sellerId) {
        try {
            Users seller = validateSeller(sellerId);

            SaleItem existing = saleItemRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("SaleItem id " + id + " not found"));

            assertOwnership(existing, seller);

            if (request.getBrand() != null && request.getBrand().getId() != null) {
                Brand brand = brandRepository.findById(request.getBrand().getId())
                        .orElseThrow(() -> new NotFoundException("Brand not found"));

                existing.setBrand(brand);
            } else {
                throw new NotFoundException("Brand is required");
            }

            modelMapper.map(request, existing);
            
            SaleItem updatedItem = saleItemRepository.save(existing);

            updatedItem.setImages(saleItemImageService.getSaleItemImagesEntities(id));
            
            return updatedItem;
        } catch (Exception e) {
            throw new BadRequestException("Update failed: (" + e.getMessage() + ")");
        }
    }

    public SaleItem updateSaleItemWithImages(Integer id, UpdateSaleItemRequest request, Long sellerId) {
        try {
            Users seller = validateSeller(sellerId);
            SaleItem existing = saleItemRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("SaleItem id " + id + " not found"));

            assertOwnership(existing, seller);

            if (request.getSaleItem() != null) {
                if (request.getSaleItem().getBrand() == null || request.getSaleItem().getBrand().getId() == null) {
                    throw new NotFoundException("Brand is required");
                }
                Brand brand = brandRepository.findById(request.getSaleItem().getBrand().getId())
                        .orElseThrow(() -> new NotFoundException("Brand not found"));
                existing.setBrand(brand);

                modelMapper.map(request.getSaleItem(), existing);
                existing = saleItemRepository.save(existing);
            }

            if (request.getImageInfos() != null && !request.getImageInfos().isEmpty()) {
                saleItemImageService.updateImagesForSaleItem(existing, request.getImageInfos());
            }

            existing.setImages(saleItemImageService.getSaleItemImagesEntities(id));

            return existing;
        } catch (Exception e) {
            throw new BadRequestException("Update failed: (" + e.getMessage() + ")");
        }
    }


    public void deleteSaleItem(Integer id) {
        SaleItem existing = saleItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("id not found"));

        saleItemImageService.deleteAllImages(id);
        
        saleItemRepository.delete(existing);
    }

    public PaginationResponse<SaleItemResponse> getFilteredItems(SaleItemPaginationRequest request) {
        Sort sort = Sort.by(
                new Sort.Order(Sort.Direction.fromString(request.getSortDirection()), request.getSortField()),
                new Sort.Order(Sort.Direction.ASC, "id")
        );

        if (request.getPage() == null) {
            throw new ParameterMissingException("Required parameter 'page' is not present.");
        }

        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

        Specification<SaleItem> spec = buildSpecification(request);

        Page<SaleItem> page = saleItemRepository.findAll(spec, pageable);

        List<SaleItemResponse> contents = listMapper.mapList(
                page.getContent(),
                SaleItemResponse.class,
                (source, target) -> {
                    List<SaleItemImageResponse> images = saleItemImageService.getSaleItemImages(source.getId());
                    target.setSaleItemImages(images);
                }
        );

        return SearchPaginationResponse.<SaleItemResponse>builder()
                .content(contents)
                .first(page.isFirst())
                .last(page.isLast())
                .page(page.getNumber())
                .size(page.getSize())
                .totalPages(page.getTotalPages())
                .totalElements((int) page.getTotalElements())
                .sort(page.getSort().toString())
                .searchKeyword(request.getSearchKeyword())
                .build();
    }

    private Specification<SaleItem> buildSpecification(SaleItemPaginationRequest request) {
        Specification<SaleItem> spec = Specification.where(null);

        if (request.getSearchKeyword() != null && !request.getSearchKeyword().trim().isEmpty()) {
            String[] keywords = request.getSearchKeyword().trim().toLowerCase().split("\\s+");
            spec = spec.and((root, query, cb) -> {
                List<Predicate> allFieldPredicates = new ArrayList<>();

                for (String keyword : keywords) {
                    if (!keyword.trim().isEmpty()) {
                        String searchPattern = "%" + keyword.trim() + "%";
                        Predicate descriptionPredicate = cb.like(cb.lower(root.get("description").as(String.class)), searchPattern);
                        Predicate modelPredicate = cb.like(cb.lower(root.get("model")), searchPattern);
                        Predicate colorPredicate = cb.like(cb.lower(root.get("color")), searchPattern);

                        Predicate keywordPredicate = cb.or(descriptionPredicate, modelPredicate, colorPredicate);
                        allFieldPredicates.add(keywordPredicate);
                    }
                }

                return cb.and(allFieldPredicates.toArray(new Predicate[0]));
            });
        }

        if (request.getFilterBrands() != null && !request.getFilterBrands().isEmpty()) {
            spec = spec.and((root, query, cb) -> root.get("brand").get("name").in(request.getFilterBrands()));
        }

        if (request.getFilterStorages() != null && !request.getFilterStorages().isEmpty()) {
            spec = spec.and((root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<>();
        
                List<String> nonNullValues = request.getFilterStorages().stream()
                        .filter(s -> !"null".equalsIgnoreCase(s))
                        .toList();
        
                if (!nonNullValues.isEmpty()) {
                    predicates.add(root.get("storageGb").in(nonNullValues));
                }
        
                if (request.getFilterStorages().stream().anyMatch("null"::equalsIgnoreCase)) {
                    predicates.add(cb.isNull(root.get("storageGb")));
                }
        
                return cb.or(predicates.toArray(new Predicate[0]));
            });
        }
        

        Integer lower = request.getFilterPriceLower();
        Integer upper = request.getFilterPriceUpper();

        if (lower != null && upper != null) {
            if (lower > upper) {
                int temp = lower;
                lower = upper;
                upper = temp;
            }
            final Integer minPrice = upper;
            final Integer maxPrice = lower;
            spec = spec.and((root, query, cb) -> cb.between(root.get("price"), maxPrice, minPrice));

        } else if (lower != null) {
            final Integer minPrice = lower;
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), minPrice));
        } else if (upper != null) {
            final Integer maxPrice = upper;
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), maxPrice));
        }

        return spec;
    }

    public PaginationResponse<SaleItemListItemResponse> getSellerSaleItemsById(SellerSaleItemRequest request, Long tokenUserId) {
        if (!request.getId().equals(tokenUserId)) {
            throw new ForbiddenException("Seller ID in token does not match requested seller ID" + request.getId() + " " + tokenUserId);
        }

        Users seller = usersRepository.findByIdAndUserType(request.getId(), UserTypes.SELLER)
                .orElseThrow(() -> new UnauthorizedException("Seller not found"));

        if (seller.getIsActive() != UserStatus.ACTIVE) {
            throw new ForbiddenException("User is not active");
        }

        Pageable pageable = PageRequest.of(
                Math.max(0, request.getPage()),
                Math.max(1, request.getSize()),
                buildSort(request.getSortField(), request.getSortDirection())
        );

        Page<SaleItem> p = saleItemRepository.findBySellerId(request.getId(), pageable);

        List<SaleItemListItemResponse> content = p.getContent().stream()
                .map(si -> SaleItemListItemResponse.builder()
                        .id(si.getId().longValue())
                        .model(si.getModel())
                        .brandName(si.getBrand().getName())
                        .price(si.getPrice())
                        .storageGb(si.getStorageGb())
                        .ramGb(si.getRamGb())
                        .color(si.getColor())
                        .seller(ItemSellerResponse.builder()
                                .id(seller.getId())
                                .nickname(seller.getNickName()) // หรือ username ให้ตรงสเปกของคุณ
                                .build())
                        .build())
                .toList();

        return PaginationResponse.<SaleItemListItemResponse>builder()
                .content(content)
                .first(p.isFirst())
                .last(p.isLast())
                .page(p.getNumber())
                .size(p.getSize())
                .totalPages(p.getTotalPages())
                .totalElements(p.getTotalElements())
                .sort(pageable.getSort().toString())
                .build();
    }

    private Sort buildSort(String sortField, String sortDirection) {
        Set<String> allowed = Set.of("id", "model", "price", "storageGb", "ramGb", "color");
        String field = allowed.contains(sortField) ? sortField : "id";
        Sort.Direction dir = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, field);
    }

    private Users validateSeller(Long sellerId) {
        if (sellerId == null) {
            throw new UnauthorizedException("Authentication is required.");
        }

        Users seller = usersRepository.findById(sellerId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        if (seller.getUserType() != UserTypes.SELLER) {
            throw new ForbiddenException("Only sellers can perform this action.");
        }

        if (seller.getIsActive() != UserStatus.ACTIVE) {
            throw new ForbiddenException("User is not active");
        }

        return seller;
    }

    private void assertOwnership(SaleItem saleItem, Users seller) {
        if (saleItem.getSeller() == null) {
            throw new ForbiddenException("Sale item is not associated with a seller.");
        }

        if (!saleItem.getSeller().getId().equals(seller.getId())) {
            throw new ForbiddenException("You are not allowed to modify this sale item.");
        }
    }
}
