package int221.integratedBackend.dtos.response;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class GalleryList {
    private Integer id;
    private String model;
    private String brandName;
    private String description;
    private Integer price;
    private Integer ramGb;
    private Integer storageGb;
    private String color;
    private List<SaleItemImageResponse> saleItemImages;
}
