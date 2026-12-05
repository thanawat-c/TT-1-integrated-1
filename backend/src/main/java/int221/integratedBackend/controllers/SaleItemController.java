package int221.integratedBackend.controllers;

import int221.integratedBackend.dtos.request.AddSaleItemRequest;
import int221.integratedBackend.dtos.request.EditSaleItemRequest;
import int221.integratedBackend.dtos.response.GalleryList;
import int221.integratedBackend.dtos.response.GalleryDetail;
import int221.integratedBackend.dtos.response.SaleItemResponse;
import int221.integratedBackend.entities.SaleItem;
import int221.integratedBackend.services.SaleItemService;
import int221.integratedBackend.utils.ListMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "SaleItem", description = "SaleItem API Sprint 1")
@RestController
@RequestMapping("/v1/sale-items")
@RequiredArgsConstructor
public class SaleItemController {

    private final SaleItemService saleItemService;

    private final ModelMapper modelMapper;

    private final ListMapper listMapper;

    @Operation(summary = "Get all sale items", description = "Get all sale items")
    @GetMapping
    public ResponseEntity<List<GalleryList>> getAllSaleItems() {
        List<SaleItem> saleItems = saleItemService.getAllSaleItems();
        return ResponseEntity.ok(listMapper.mapList(saleItems, GalleryList.class));
    }

    @Operation(summary = "Get sale item by id", description = "Get sale item by id")
    @GetMapping("/{id}")
    public ResponseEntity<GalleryDetail> getSaleItemById(@PathVariable Integer id) {
        SaleItem saleItem = saleItemService.getSaleItemById(id);
        GalleryDetail galleryDetailDTO = modelMapper.map(saleItem, GalleryDetail.class);
        return ResponseEntity.status(HttpStatus.OK).body(galleryDetailDTO);
    }

    @Operation(summary = "Create new sale item")
    @PostMapping
    public ResponseEntity<SaleItemResponse> createSaleItem(@RequestBody AddSaleItemRequest dto, HttpServletRequest request) {
        Long userIdFromToken = (Long) request.getAttribute("userIdFromToken");
        SaleItem item = saleItemService.createSaleItem(dto, userIdFromToken);
        SaleItemResponse response = modelMapper.map(item, SaleItemResponse.class);
        response.setBrandName(item.getBrand().getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Edit sale item")
    @PutMapping("/{id}")
    public ResponseEntity<SaleItemResponse> updateSaleItem(
            @PathVariable Integer id,
            @Valid @RequestBody EditSaleItemRequest request,
            HttpServletRequest httpServletRequest) {
        Long userIdFromToken = (Long) httpServletRequest.getAttribute("userIdFromToken");
        SaleItem updatedItem = saleItemService.editSaleItem(id, request, userIdFromToken);
        SaleItemResponse response = modelMapper.map(updatedItem, SaleItemResponse.class);

        response.setBrandName(updatedItem.getBrand().getName());

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Delete sale item")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSaleItem(@PathVariable Integer id) {
        saleItemService.deleteSaleItem(id);
        return ResponseEntity.noContent().build();
    }
}
