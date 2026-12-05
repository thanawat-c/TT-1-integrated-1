package int221.integratedBackend.dtos.response;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;


@Getter
@Setter
@SuperBuilder
public class SearchPaginationResponse<T> extends PaginationResponse<T> {
    private String searchKeyword;
}
