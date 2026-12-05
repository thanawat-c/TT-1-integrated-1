package int221.integratedBackend.dtos.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SellerSaleItemRequest extends PaginationRequest {
    @NotNull(message = "Seller id is required")
    private Long id;
}
