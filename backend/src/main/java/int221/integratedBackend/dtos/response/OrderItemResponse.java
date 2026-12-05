package int221.integratedBackend.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemResponse {
    private Integer no;
    private Long saleItemId;
    private Integer price;
    private Integer quantity;
    private String description;
}
