package int221.integratedBackend.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ItemSellerResponse {
    private Long id;

    @JsonProperty("userName")
    private String nickname;
}
