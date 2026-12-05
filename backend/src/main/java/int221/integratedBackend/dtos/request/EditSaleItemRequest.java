package int221.integratedBackend.dtos.request;


import com.fasterxml.jackson.annotation.JsonIgnore;
import int221.integratedBackend.dtos.response.BrandList;
import int221.integratedBackend.entities.Brand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EditSaleItemRequest {
    @NotBlank
    private String model;

    @NotBlank
    private String description;

    @JsonIgnore
    private Brand brandObject;

    private BrandList brand;

    @NotNull
    @Positive
    private Integer price;

    private Integer ramGb;
    private Double screenSizeInch;
    private Integer quantity;
    private Integer storageGb;
    private String color;

    public String getBrandName() {
        return brand != null ? brand.getName() : null;
    }


    //setter

    public void setBrand(BrandList brand) {
        this.brand = brand;
        if (brand != null) {
            this.brandObject = new Brand();
            this.brandObject.setName(brand.getName());
        } else {
            this.brandObject = null;
        }
    }

    public void setModel(String model) {
        this.model = model != null ? model.trim() : null;
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : null;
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
