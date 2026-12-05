package int221.integratedBackend.controllers;

import int221.integratedBackend.dtos.request.AddSaleItemRequest;
import int221.integratedBackend.dtos.request.SaleItemPaginationRequest;
import int221.integratedBackend.dtos.request.UpdateSaleItemRequest;
import int221.integratedBackend.dtos.response.GalleryDetail;
import int221.integratedBackend.dtos.response.PaginationResponse;
import int221.integratedBackend.dtos.response.SaleItemImageResponse;
import int221.integratedBackend.dtos.response.SaleItemResponse;
import int221.integratedBackend.entities.SaleItem;
import int221.integratedBackend.services.SaleItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v2/sale-items")
@Tag(name = "Pagination", description = "Pagination API for SaleItem")
public class SaleItemV2Controller {

    private final SaleItemService saleItemService;
    private final ModelMapper modelMapper;

    @Operation(summary = "Get sale items with pagination and search", description = "Get sale items with pagination, filtering, and search functionality. Search works in description, model, and color fields. Can be combined with existing filters.")
    @GetMapping
    public ResponseEntity<PaginationResponse<SaleItemResponse>> getSaleItems(@Valid SaleItemPaginationRequest request) {
        PaginationResponse<SaleItemResponse> result = saleItemService.getFilteredItems(request);

        result.getContent().forEach(response -> {
            List<SaleItemImageResponse> imageResponses = response.getSaleItemImages().stream()
                    .map(image -> {
                        SaleItemImageResponse imageResponse = new SaleItemImageResponse();
                        imageResponse.setId(image.getId());
                        imageResponse.setFileName(image.getFileName());
                        imageResponse.setImageViewOrder(image.getImageViewOrder());
                        imageResponse.setOriginalFileName(image.getOriginalFileName());
                        return imageResponse;
                    })
                    .collect(Collectors.toList());
            response.setSaleItemImages(imageResponses);
        });

        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Get sale item by id", description = "Get sale item by id")
    @GetMapping("/{id}")
    public ResponseEntity<GalleryDetail> getSaleItemById(@PathVariable Integer id) {
        SaleItem saleItem = saleItemService.getSaleItemById(id);
        GalleryDetail galleryDetailDTO = modelMapper.map(saleItem, GalleryDetail.class);
        
        if (saleItem.getImages() != null && !saleItem.getImages().isEmpty()) {
            List<SaleItemImageResponse> imageResponses = saleItem.getImages().stream()
                    .map(image -> {
                        SaleItemImageResponse imageResponse = new SaleItemImageResponse();
                        imageResponse.setId(image.getId());
                        imageResponse.setFileName(image.getFileName());
                        imageResponse.setImageViewOrder(image.getImageViewOrder());
                        imageResponse.setOriginalFileName(image.getOriginalFileName());
                        return imageResponse;
                    })
                    .collect(Collectors.toList());
            galleryDetailDTO.setSaleItemImages(imageResponses);
        }
        
        return ResponseEntity.status(HttpStatus.OK).body(galleryDetailDTO);
    }

    @Operation(summary = "Create new sale item")
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<SaleItemResponse> createSaleItem(@ModelAttribute AddSaleItemRequest dto, HttpServletRequest request) {
        Long userIdFromToken = (Long) request.getAttribute("userIdFromToken");
        SaleItem item = saleItemService.createSaleItem(dto, userIdFromToken);
        SaleItemResponse response = modelMapper.map(item, SaleItemResponse.class);
        response.setBrandName(item.getBrand().getName());
        
        // Add images to response
        if (item.getImages() != null && !item.getImages().isEmpty()) {
            List<SaleItemImageResponse> imageResponses = item.getImages().stream()
                    .map(image -> {
                        SaleItemImageResponse imageResponse = new SaleItemImageResponse();
                        imageResponse.setId(image.getId());
                        imageResponse.setFileName(image.getFileName());
                        imageResponse.setImageViewOrder(image.getImageViewOrder());
                        imageResponse.setOriginalFileName(image.getOriginalFileName());
                        return imageResponse;
                    })
                    .collect(Collectors.toList());
            response.setSaleItemImages(imageResponses);
        }
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get distinct storage sizes", description = "Return ascending distinct storage sizes (exclude null)")
    @GetMapping("/storage-sizes")
    public ResponseEntity<List<Integer>> getDistinctStorageSizes() {
        return ResponseEntity.ok(saleItemService.getDistinctStorageSizes());
    }

    @Operation(summary = "Update sale item with images using status-based management")
    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<SaleItemResponse> updateSaleItemWithImages(
            @PathVariable Integer id,
            @ModelAttribute UpdateSaleItemRequest request,
            HttpServletRequest httpServletRequest) {

        Long userIdFromToken = (Long) httpServletRequest.getAttribute("userIdFromToken");
        SaleItem updatedItem = saleItemService.updateSaleItemWithImages(id, request, userIdFromToken);
        SaleItemResponse response = modelMapper.map(updatedItem, SaleItemResponse.class);
        response.setBrandName(updatedItem.getBrand().getName());
        
        // Add images to response
        if (updatedItem.getImages() != null && !updatedItem.getImages().isEmpty()) {
            List<SaleItemImageResponse> imageResponses = updatedItem.getImages().stream()
                    .map(image -> {
                        SaleItemImageResponse imageResponse = new SaleItemImageResponse();
                        imageResponse.setId(image.getId());
                        imageResponse.setFileName(image.getFileName());
                        imageResponse.setImageViewOrder(image.getImageViewOrder());
                        imageResponse.setOriginalFileName(image.getOriginalFileName());
                        return imageResponse;
                    })
                    .collect(Collectors.toList());
            response.setSaleItemImages(imageResponses);
        }
        
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Delete sale item")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSaleItem(@PathVariable Integer id) {
        saleItemService.deleteSaleItem(id);
        return ResponseEntity.noContent().build();
    }
}
