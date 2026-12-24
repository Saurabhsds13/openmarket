package com.openmarket.shared.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Title and description shown at the top of the Swagger UI page. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openMarketApi() {
        return new OpenAPI().info(new Info()
                .title("OpenMarket API")
                .version("v1")
                .description("""
                        Educational stock-market simulator inspired by the Indian market.
                        Simulation only: no real exchange, no real money, fictional data.
                        Decimal values (money, prices, tick sizes) are JSON strings to avoid precision loss.""")
                .license(new License().name("MIT")));
    }
}
