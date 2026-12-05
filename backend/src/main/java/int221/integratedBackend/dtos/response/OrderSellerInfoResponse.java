package int221.integratedBackend.dtos.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderSellerInfoResponse extends UserProfileResponse {
    @JsonIgnore
    private String phoneNumber;

    @JsonIgnore
    private String nickName;
}
