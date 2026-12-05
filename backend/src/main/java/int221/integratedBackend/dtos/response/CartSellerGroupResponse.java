package int221.integratedBackend.dtos.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CartSellerGroupResponse {
    private Long cartId;
    private Long sellerId;
    private String sellerNickName;
    private String sellerFullName;
    private List<CartItemResponse> items;
}
