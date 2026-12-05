package int221.integratedBackend.dtos.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CartResponse {
    private Long buyerId;
    private List<CartSellerGroupResponse> sellers;
}
