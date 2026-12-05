package int221.integratedBackend.dtos.request;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BrandRequest {
    private String name;
    private String websiteUrl;
    private String countryOfOrigin;
    @JsonProperty("isActive")
    private Boolean isActive;
}
