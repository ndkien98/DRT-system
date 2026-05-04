package com.dac.drt.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI drtOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("DRT System API")
                        .description("Demand Responsive Transit - Core Service API Documentation")
                        .version("1.0.0-MVP")
                        .contact(new Contact()
                                .name("DRT Team")
                                .email("dev@drt.vn")));
    }
}
