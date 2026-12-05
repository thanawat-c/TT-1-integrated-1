package int221.integratedBackend.dtos.request;

import int221.integratedBackend.annotations.ValidEmail;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForgotPasswordRequest {
    @NotBlank(message = "Email is required")
    @ValidEmail
    private String email;

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
    }
}
