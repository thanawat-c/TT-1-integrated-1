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
public class UpdateSaleItemRequest {
    private SaleItemDetail saleItem;
    private List<SaleItemImageUpdateRequest> imageInfos;

    @Getter
    @Setter
    public static class SaleItemDetail {
        @NotBlank
        private String model;

        @NotNull
        private BrandList brand; // ใช้ brand.id สำหรับอ้างอิง

        @NotBlank
        private String description;

        @NotNull @Positive
        private Integer price;

        private Integer ramGb;
        private Double screenSizeInch;
        private Integer quantity;
        private Integer storageGb;
        private String color;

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

    @Getter
    @Setter
    public static class SaleItemImageUpdateRequest {
        private Integer id; // ID ของรูปภาพเดิม (null สำหรับรูปใหม่)
        private String fileName; // ชื่อไฟล์เดิม
        private Integer imageViewOrder; // ลำดับการแสดง
        private String status; // "ONLINE", "DELETE", "MOVE", "NEW"
        private MultipartFile imageFile; // ไฟล์ใหม่ (สำหรับ status "NEW" เท่านั้น)
    }
}
