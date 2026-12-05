package int221.integratedBackend.dtos.response;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
public class OrderUserSellerResponse<T> extends PaginationResponse<T> {
}
