package int221.integratedBackend.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.email-verification.expiration}")
    private Long emailVerificationExpiration;

    @Value("${jwt.access-token.expiration:1800000}") // 30 min
    private Long accessTokenExpiration;

    @Value("${jwt.refresh-token.expiration:86400000}") // 24 hrs
    private Long refreshTokenExpiration;

    @Value("${jwt.password-reset.expiration:3600000}") // 1 hr
    private Long passwordResetExpiration;

    @Value("${jwt.issuer:http://intproj24.sit.kmutt.ac.th/tt1}")
    private String issuer;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateEmailVerificationToken(String email, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", email);
        claims.put("userId", userId);
        claims.put("type", "email-verification");

        return Jwts.builder()
                .issuer(issuer)
                .claim("email", email)
                .claim("userId", userId)
                .claim("type", "email-verification")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + emailVerificationExpiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    public Claims validateEmailVerificationToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new RuntimeException("Invalid JWT token: " + e.getMessage());
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            
            return claims.getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return true;
        }
    }

    public boolean isAccessToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String tokenType = claims.get("type", String.class);
            return "access".equals(tokenType);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isRefreshToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String tokenType = claims.get("type", String.class);
            return "refresh".equals(tokenType);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isPasswordResetToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String tokenType = claims.get("type", String.class);
            return "password-reset".equals(tokenType);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Claims validateTokenAndGetClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new RuntimeException("Invalid JWT token: " + e.getMessage());
        }
    }

    public String getEmailFromToken(String token) {
        Claims claims = validateTokenAndGetClaims(token);
        return claims.get("email", String.class);
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = validateTokenAndGetClaims(token);
        // Support both keys used across tokens: "userId" (email verification) and "id" (access/refresh)
        Long id = claims.get("userId", Long.class);
        if (id == null) {
            Object idObj = claims.get("id");
            if (idObj instanceof Integer) {
                return ((Integer) idObj).longValue();
            }
            if (idObj instanceof Long) {
                return (Long) idObj;
            }
        }
        return id;
    }

    public boolean isEmailVerificationToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            
            String tokenType = claims.get("type", String.class);
            return "email-verification".equals(tokenType);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String generateAccessToken(String email, Long userId, String nickname, String role) {
        return Jwts.builder()
                .issuer(issuer)
                
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .claim("email", email)
                .claim("id", userId)
                .claim("nickname", nickname)
                .claim("role", role)
                .claim("type", "access")
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    public String generateRefreshToken(String email, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", email);
        claims.put("id", userId);
        claims.put("type", "refresh");

        return Jwts.builder()
                .issuer(issuer)
                .claim("email", email)
                .claim("id", userId)
                .claim("type", "refresh")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    public String generatePasswordResetToken(String email, Long userId) {
        return Jwts.builder()
                .issuer(issuer)
                .claim("email", email)
                .claim("id", userId)
                .claim("type", "password-reset")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + passwordResetExpiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

}
