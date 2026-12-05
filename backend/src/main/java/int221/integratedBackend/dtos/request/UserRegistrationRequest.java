package int221.integratedBackend.dtos.request;

import int221.integratedBackend.annotations.ValidNationalId;
import int221.integratedBackend.annotations.ValidPassword;
import int221.integratedBackend.annotations.ValidSellerFields;
import int221.integratedBackend.annotations.ValidEmail;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@ValidSellerFields
public class UserRegistrationRequest {

    @ValidEmail
    @NotBlank(message = "Email is required")
    @Size(max = 50, message = "Email must not exceed 50 characters")
    private String email;

    @NotBlank(message = "Password is required or not meet the format")
    @ValidPassword
    private String password;

    @NotBlank(message = "Nickname is required")
    private String nickName;

    @NotBlank(message = "Full name is required")
    @Size(min = 4, max = 40, message = "Full name must be between 4 and 40 characters")
    private String fullName;

    @NotBlank(message = "Role is required")
    @Pattern(regexp = "BUYER|SELLER", message = "Role must be either BUYER or SELLER")
    private String userType;
    private String phoneNumber;
    private String bankAccount;
    private String bankName;
    private String idCardNumber;
    private MultipartFile nationalIdPhotoFront;
    private MultipartFile nationalIdPhotoBack;

    public void setNickName(String nickname) {
        this.nickName = nickname == null ? null : nickname.trim();
    }

    public void setFullName(String fullname) {
        this.fullName = fullname == null ? null : fullname.trim();
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
    }

    public void setPassword(String password) {
        this.password = password == null ? null : password.trim();
    }
}
