package int221.integratedBackend.dtos.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddCartItemRequest {

    @NotNull
    @Positive
    private Integer saleItemId;

    @NotNull
    @Min(1)
    private Integer quantity;
}
