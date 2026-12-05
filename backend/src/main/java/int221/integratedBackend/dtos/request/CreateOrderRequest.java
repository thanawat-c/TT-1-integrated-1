package int221.integratedBackend.dtos.request;

import int221.integratedBackend.dtos.response.OrderItemResponse;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CreateOrderRequest {
    @NotNull
    @Positive
    private Long buyerId;

    @NotNull
    @Positive
    private Long sellerId;

    @NotNull
    private LocalDateTime orderDate;

    @NotNull
    @Size(max = 255)
    private String shippingAddress;
    
    private String orderNote;
    private OrderItemResponse[] orderItems;
    private String orderStatus;


}
