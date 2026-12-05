package int221.integratedBackend.controllers;


import int221.integratedBackend.dtos.request.UpdateUserProfileRequest;
import int221.integratedBackend.dtos.response.OrderUserBuyerResponse;
import int221.integratedBackend.dtos.response.OrderResponse;
import int221.integratedBackend.services.OrderService;
import int221.integratedBackend.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("myProfileController")
@RequiredArgsConstructor
@RequestMapping("/v2/users")
public class ProfileController {

    private final UserService userService;
    private final OrderService orderService;

    @Operation(summary = "Get user by id", description = "Retrieve a registered user by their ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserProfilerId(
            @PathVariable Long id,
            HttpServletRequest request
    ) {
        Long tokenUserId = (Long) request.getAttribute("userIdFromToken");
        Object user = userService.getUserProfileById(id, tokenUserId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(user);
    }

    @Operation(summary = "Update user profile", description = "Update a registered user's profile by their ID")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUserProfile(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserProfileRequest dto,
            HttpServletRequest request
    ) {
        Long tokenUserId = (Long) request.getAttribute("userIdFromToken");
        if (tokenUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Missing or invalid token");
        }
        Object updatedUser = userService.updateUserProfile(id, tokenUserId, dto);
        return ResponseEntity.status(HttpStatus.OK)
                .body(updatedUser);
    }

    @Operation(
            summary = "Get all buyer's orders",
            description = "Retrieves paginated list of orders for a specific buyer. Supports pagination and sorting."
    )
    @GetMapping("/{id}/orders")
    public ResponseEntity<?> getAllBuyerOrders(
            @Parameter(description = "Buyer ID", required = true)
            @PathVariable @NotNull Long id,
            Pageable pageable,
            HttpServletRequest httpRequest) {
        Long tokenUserId = (Long) httpRequest.getAttribute("userIdFromToken");

        OrderUserBuyerResponse<OrderResponse> orders = orderService.getAllBuyerOrders(id, tokenUserId, pageable);
        return ResponseEntity.ok(orders);
    }
}
