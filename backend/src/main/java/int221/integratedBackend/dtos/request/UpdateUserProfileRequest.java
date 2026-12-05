package int221.integratedBackend.dtos.request;

import jakarta.validation.constraints.Null;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserProfileRequest {
    private String nickName;
    private String fullName;

    @Null(message = "Email is read-only")
    private String email;

    @Null(message = "Password is read-only")
    private String password;

    @Null(message = "Phone number is read-only")
    private String phoneNumber;

    @Null(message = "Bank account is read-only")
    private String bankAccount;

    @Null(message = "Bank name is read-only")
    private String bankName;

    @Null(message = "National ID number is read-only")
    private String idCardNumber;

    public void setNickName(String nickName) {
        if (nickName != null && !nickName.trim().isEmpty()) {
            this.nickName = nickName;
        }
    }

    public void setFullName(String fullName) {
        if (fullName != null && !fullName.trim().isEmpty()) {
            this.fullName = fullName;
        }
    }
}
