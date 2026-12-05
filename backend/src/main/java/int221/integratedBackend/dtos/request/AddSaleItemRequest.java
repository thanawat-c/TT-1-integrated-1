package int221.integratedBackend.dtos.request;

import int221.integratedBackend.dtos.response.BrandList;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
public class AddSaleItemRequest {
    @NotBlank
    private String model;

    @NotNull
    private BrandList brand;

    @NotBlank
    private String description;

    @NotNull @Positive
    private Integer price;

    private Integer ramGb;
    private Double screenSizeInch;
    private Integer quantity;
    private Integer storageGb;
    private String color;

    // รูปภาพสำหรับ sale item
    private List<SaleItemImageRequest> images;

    @Getter
    @Setter
    public static class SaleItemImageRequest {
        private MultipartFile imageFile;
        private Integer imageViewOrder;
    }

    public void setModel(String model) {
        this.model = model.trim();
    }

    public void setDescription(String description) {
        this.description = description.trim();
    }

    public void setColor(String color) {
        if (color != null) {
            String trimmedColor = color.trim();
            this.color = trimmedColor.isEmpty() ? null : trimmedColor;
        } else {
            this.color = null;
        }
    }

    public void setQuantity(Integer quantity) {
        if (quantity == null || quantity < 0) {
            this.quantity = 1;
        } else {
            this.quantity = quantity;
        }
    }
}
