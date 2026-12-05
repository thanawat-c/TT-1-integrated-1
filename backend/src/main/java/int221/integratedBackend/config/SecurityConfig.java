package int221.integratedBackend.config;

import int221.integratedBackend.filters.JwtFilter;
import int221.integratedBackend.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new Argon2PasswordEncoder(16, 32, 1, 4096, 4);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .exceptionHandling(exception -> exception.authenticationEntryPoint(customAuthenticationEntryPoint))
                .authorizeHttpRequests(authz -> authz
                        // User APIs
                        .requestMatchers(HttpMethod.POST, "/v2/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v2/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v2/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v2/auth/forgot-password").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v2/auth/reset-password").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v2/auth/verify-email").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/v2/auth/verify-email").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/v2/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/v2/users/**").permitAll()
                        .requestMatchers(HttpMethod.PUT,  "/v2/users/**").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/v2/sellers/**").permitAll()
                        .requestMatchers(HttpMethod.POST,  "/v2/orders/**").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/v2/orders/**").permitAll()
                        .requestMatchers(HttpMethod.PATCH, "/v2/orders/**").permitAll()

                        .requestMatchers(HttpMethod.POST,  "/v1/cart/**").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/v1/cart/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE,  "/v1/cart/**").permitAll()
                        .requestMatchers(HttpMethod.PATCH,  "/v1/cart/**").permitAll()


                        // Brand APIs
                        .requestMatchers(HttpMethod.GET,  "/v1/brands/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/brands").permitAll()
                        .requestMatchers(HttpMethod.PUT,  "/v1/brands/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/v1/brands/**").permitAll()

                        // SaleItem v1 APIs
                        .requestMatchers(HttpMethod.GET, "/v1/sale-items/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/sale-items").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/v1/sale-items/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/v1/sale-items/**").permitAll()

                        // SaleItem v2 APIs
                        .requestMatchers(HttpMethod.GET, "/v2/sale-items/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v2/sale-items").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/v2/sale-items/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/v2/sale-items/**").authenticated()

                        // Images (uploads)
                        .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()

                        // Other requests must be authenticated
                        .anyRequest().authenticated()
                )
        .addFilterBefore(new JwtFilter(jwtUtil), org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
