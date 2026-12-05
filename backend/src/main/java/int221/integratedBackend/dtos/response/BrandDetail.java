package int221.integratedBackend.dtos.response;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import int221.integratedBackend.entities.SaleItem;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BrandDetail {
    private Integer id;
    private String name;
    private String websiteUrl;
    private String countryOfOrigin;

    @JsonProperty("isActive")
    private Boolean isActive;
    private int noOfSaleItems;
    private String createdOn;
    private String updatedOn;

    @JsonIgnore
    private List<SaleItem> saleItems;

    public int getNoOfSaleItems() {
        return saleItems != null ? saleItems.size() : 0;
    }
}
