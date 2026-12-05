package int221.integratedBackend.dtos.response;


import int221.integratedBackend.entities.Brand;
import jdk.jshell.Snippet;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class SaleItemListItemResponse {
    private Long id;
    private String model;
    private String brandName;
    private Integer price;
    private Integer storageGb;
    private Integer ramGb;
    private String color;
    private ItemSellerResponse seller;

}
