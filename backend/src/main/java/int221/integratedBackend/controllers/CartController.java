package int221.integratedBackend.controllers;

import int221.integratedBackend.dtos.request.AddCartItemRequest;
import int221.integratedBackend.dtos.request.UpdateCartItemQuantityRequest;
import int221.integratedBackend.dtos.response.CartResponse;
import int221.integratedBackend.services.CartService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(summary = "Get current buyer cart")
    @GetMapping
    public ResponseEntity<?> getCart(HttpServletRequest request) {
        Long tokenUserId = (Long) request.getAttribute("userIdFromToken");
        if (tokenUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        CartResponse response = cartService.getCart(tokenUserId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Add item to cart")
    @PostMapping("/items")
    public ResponseEntity<?> addItem(@Valid @RequestBody AddCartItemRequest addCartItemRequest,
                                     HttpServletRequest request) {
        Long tokenUserId = (Long) request.getAttribute("userIdFromToken");
        if (tokenUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        CartResponse response = cartService.addItem(tokenUserId, addCartItemRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update cart item quantity")
    @PatchMapping("/items/{cartItemId}")
    public ResponseEntity<?> updateItemQuantity(@PathVariable Long cartItemId,
                                                @Valid @RequestBody UpdateCartItemQuantityRequest updateRequest,
                                                HttpServletRequest request) {
        Long tokenUserId = (Long) request.getAttribute("userIdFromToken");
        if (tokenUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        CartResponse response = cartService.updateItemQuantity(tokenUserId, cartItemId, updateRequest);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Remove a cart item")
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<?> removeItem(@PathVariable Long cartItemId, HttpServletRequest request) {
        Long tokenUserId = (Long) request.getAttribute("userIdFromToken");
        if (tokenUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        cartService.removeItem(tokenUserId, cartItemId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Clear cart entries for a seller")
    @DeleteMapping("/sellers/{sellerId}")
    public ResponseEntity<?> clearSellerCart(@PathVariable Long sellerId, HttpServletRequest request) {
        Long tokenUserId = (Long) request.getAttribute("userIdFromToken");
        if (tokenUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        cartService.clearSellerCart(tokenUserId, sellerId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Clear entire cart")
    @DeleteMapping
    public ResponseEntity<?> clearCart(HttpServletRequest request) {
        Long tokenUserId = (Long) request.getAttribute("userIdFromToken");
        if (tokenUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        cartService.clearCart(tokenUserId);
        return ResponseEntity.noContent().build();
    }
}
