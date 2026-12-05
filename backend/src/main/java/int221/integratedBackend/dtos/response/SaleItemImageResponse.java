package int221.integratedBackend.dtos.response;

import lombok.Data;

@Data
public class SaleItemImageResponse {
    private Integer id;
    private String fileName;
    private Integer imageViewOrder;
    private String originalFileName;
}
