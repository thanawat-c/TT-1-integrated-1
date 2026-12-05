package int221.integratedBackend.dtos.request;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jdk.jfr.Description;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaginationRequest {
    @Description("Page is required and must be greater than or equal to 0")
    @NotNull(message = "Page size is required")
    @Min(value = 0, message = "Page must be greater than or equal to 0")
    private Integer page = 0;
    @Min(value = 1, message = "Size must be greater than or equal to 1")
    private Integer size = 10;
    private String sortField = "createdOn";
    private String sortDirection = "ASC";
}
