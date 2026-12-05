package int221.integratedBackend.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(
                        "http://localhost:3000",
                        "http://localhost:5500",
                        "https://intproj24.sit.kmutt.ac.th",
                        "http://intproj24.sit.kmutt.ac.th",
                        "https://ip24tt1.sit.kmutt.ac.th",
                        "http://ip24tt1.sit.kmutt.ac.th",
                        "http://localhost:5173",
                        "https://localhost:5173"
                )
                .allowedMethods("GET", "PATCH" , "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Origin", "Accept", "Content-Type", "Authorization", "X-Requested-With", "Credentials")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
