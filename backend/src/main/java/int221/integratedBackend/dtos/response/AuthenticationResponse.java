package int221.integratedBackend.dtos.response;


import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthenticationResponse {
    private String accessToken;

    @JsonIgnore
    private String refreshToken;
}
