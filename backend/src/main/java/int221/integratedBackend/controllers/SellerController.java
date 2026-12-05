package int221.integratedBackend.controllers;


import int221.integratedBackend.dtos.request.SellerSaleItemRequest;
import int221.integratedBackend.dtos.response.PaginationResponse;
import int221.integratedBackend.dtos.response.SaleItemListItemResponse;
import int221.integratedBackend.services.OrderService;
import int221.integratedBackend.services.SaleItemService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v2/sellers")
public class SellerController {

    private final SaleItemService saleItemService;
    private final OrderService orderService;


    @GetMapping("/{id}/sale-items")
    public ResponseEntity<PaginationResponse<SaleItemListItemResponse>> getSaleItemsBySellerId(
            @PathVariable Long id,
            @Valid @ModelAttribute SellerSaleItemRequest sellerSaleItemRequest,
            HttpServletRequest request
    ) {
        sellerSaleItemRequest.setId(id);
        Long tokenUserId = (Long) request.getAttribute("userIdFromToken");


        PaginationResponse<SaleItemListItemResponse> response =
                saleItemService.getSellerSaleItemsById(sellerSaleItemRequest, tokenUserId);

        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/{sid}/orders")
    public ResponseEntity<?> getAllOrdersBySellerId(
            @PathVariable Long sid,
            HttpServletRequest request,
            Pageable pageable
    ) {
        Long tokenUserId = (Long) request.getAttribute("userIdFromToken");
        Object orders = orderService.getAllSellerOrders(sid, tokenUserId, pageable);
        return ResponseEntity.status(HttpStatus.OK)
                .body(orders);
    }
}
