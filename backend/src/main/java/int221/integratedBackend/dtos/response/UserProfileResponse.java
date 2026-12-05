package int221.integratedBackend.dtos.response;

import int221.integratedBackend.enums.UserStatus;
import lombok.Data;

@Data
public class UserProfileResponse {

    private Long id;
    private String email;
    private String nickName;
    private String fullName;
    private String userType;
    private UserStatus isActive;
    private String phoneNumber;
}
