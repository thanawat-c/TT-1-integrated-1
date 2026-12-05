package int221.integratedBackend.dtos.response;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Getter
@Setter
@SuperBuilder
public class PaginationResponse<T> {
    private List<T> content;
    private Boolean last;
    private Boolean first;
    private int totalPages;
    private long totalElements;
    private int size;
    private String sort;
    private int page;
}
