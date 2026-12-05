package int221.integratedBackend.dtos.request;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Data
public class UploadImageRequest {
    @NotNull(message = "Image file is required")
    private MultipartFile imageFile;
    
    @NotNull(message = "Image view order is required")
    @Min(value = 1, message = "Image view order must be at least 1")
    @Max(value = 4, message = "Image view order cannot exceed 4")
    private Integer imageViewOrder;
    
    // Optional: สำหรับการย้ายตำแหน่งรูปภาพที่มีอยู่แล้ว
    private Integer oldImageViewOrder;
}
