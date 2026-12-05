package int221.integratedBackend.dtos.request;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class SaleItemPaginationRequest extends PaginationRequest{
    private List<String> filterBrands = new ArrayList<>();
    private List<String> filterStorages = new ArrayList<>();
    private Integer filterPriceLower;
    private Integer filterPriceUpper;
    private String searchKeyword;
}
