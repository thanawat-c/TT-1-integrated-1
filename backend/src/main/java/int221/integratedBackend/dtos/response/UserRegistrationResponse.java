package int221.integratedBackend.dtos.response;

import int221.integratedBackend.enums.UserStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegistrationResponse{

    private Long id;
    private String email;
    private String nickname;
    private String fullname;
    private String userType;
    private UserStatus isActive;
    private String phoneNumber;
}
