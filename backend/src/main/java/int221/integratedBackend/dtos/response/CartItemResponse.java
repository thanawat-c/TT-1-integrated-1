package int221.integratedBackend.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItemResponse {
    private Long cartItemId;
    private Integer saleItemId;
    private String model;
    private String color;
    private Integer price;
    private Integer quantity;
    private Integer availableQuantity;
    private String brandName;
    private String thumbnailFileName;
    private Integer ramGb;
    private Integer storageGb;
}
