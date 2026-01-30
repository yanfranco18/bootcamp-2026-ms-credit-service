package bootcamp.micro.credit_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI creditServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Credit Service API")
                        .description("Gestión de productos de crédito, límites y tarjetas.")
                        .version("1.0.0"));
    }
}