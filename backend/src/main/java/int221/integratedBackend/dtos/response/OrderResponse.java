package int221.integratedBackend.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderResponse {
    private Long id;
    private Long buyerId;
    @JsonProperty("buyerName")
    private String nickName;
    private OrderSellerInfoResponse seller;
    private String orderDate;
    private String paymentDate;
    private String shippingAddress;
    private String orderNote;
    private OrderItemResponse[] orderItems;
    private String orderStatus;
}
