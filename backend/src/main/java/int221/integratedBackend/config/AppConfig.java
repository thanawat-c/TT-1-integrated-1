package int221.integratedBackend.config;

import int221.integratedBackend.dtos.response.OrderItemResponse;
import int221.integratedBackend.dtos.response.OrderResponse;
import int221.integratedBackend.entities.Order;
import int221.integratedBackend.entities.OrderItem;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing
public class AppConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration()
                .setSkipNullEnabled(true)
                .setAmbiguityIgnored(true);


        return modelMapper;
    }
}
