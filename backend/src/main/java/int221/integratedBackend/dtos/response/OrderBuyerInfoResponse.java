package int221.integratedBackend.dtos.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import int221.integratedBackend.enums.UserStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderBuyerInfoResponse extends UserProfileResponse {
    @JsonIgnore
    private String email;

    @JsonProperty("username")
    private String nickName;

    @JsonIgnore
    private String fullName;

    @JsonIgnore
    private String userType;

    @JsonIgnore
    private UserStatus isActive;

    @JsonIgnore
    private String phoneNumber;
}
