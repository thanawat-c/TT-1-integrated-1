// utils/CookieUtil.java
package int221.integratedBackend.utils;

import org.springframework.http.ResponseCookie;
import java.time.Duration;

public class CookieUtil {
    public static ResponseCookie refreshCookie(String token, boolean secure, String domain) {
        return ResponseCookie.from("refreshToken", token)
                .httpOnly(true)
                .secure(secure)
//                .sameSite(secure ? "None" : "Lax")
                .sameSite("Strict")
                .path("/")
                .maxAge(Duration.ofDays(1))
                .domain(domain)
                .build();
    }

    public static ResponseCookie clearRefreshCookie(boolean secure, String domain) {
        return ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(secure)
                .sameSite(secure ? "None" : "Lax")
                .path("/")
                .maxAge(0)
                .domain(domain)
                .build();
    }
}
