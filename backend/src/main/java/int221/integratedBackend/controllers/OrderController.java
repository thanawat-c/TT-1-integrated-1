package int221.integratedBackend.controllers;

import int221.integratedBackend.dtos.request.CreateOrderRequest;
import int221.integratedBackend.dtos.response.OrderResponse;
import int221.integratedBackend.services.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("v2/orders")
public class OrderController {

    private final OrderService orderService;
    private final ModelMapper modelMapper;

    @Operation(summary = "Place an order")
    @PostMapping
    public ResponseEntity<?> placeOrder(@Valid @RequestBody CreateOrderRequest request, HttpServletRequest httpRequest) {
        Long tokenUserId = (Long) httpRequest.getAttribute("userIdFromToken");
        if (tokenUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        OrderResponse order = orderService.placeOrder(tokenUserId, request);
        OrderResponse response = modelMapper.map(order, OrderResponse.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update order view status for seller")
    @PatchMapping("/{orderId}")
    public ResponseEntity<?> updateOrder(@PathVariable Long orderId, HttpServletRequest httpRequest) {
        Long tokenUserId = (Long) httpRequest.getAttribute("userIdFromToken");
        if (tokenUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        
        orderService.updateOrderViewStatus(tokenUserId, orderId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Operation(summary = "Get order by buyer ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long tokenUserId = (Long) httpRequest.getAttribute("userIdFromToken");
        if (tokenUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        OrderResponse order = orderService.getOrderById(tokenUserId, id);
        OrderResponse response = modelMapper.map(order, OrderResponse.class);
        return ResponseEntity.ok(response);
    }
}


