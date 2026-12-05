package int221.integratedBackend.dtos.response;

import lombok.Data;

@Data
public class SellerOrderResponse{
    private Long id;
    private OrderBuyerInfoResponse buyer;
    private Long sellerId;
    private String orderDate;
    private String paymentDate;
    private String shippingAddress;
    private String orderNote;
    private OrderItemResponse[] orderItems;
    private String orderStatus;
    private boolean orderView;
}
