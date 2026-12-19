package com.capstone.ecommerce.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bookstoreOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("E-Commerce Bookstore REST API")
                        .description("Backend APIs for E-Commerce Bookstore platform covering all 12 customer journeys:\n" +
                                "- User Authentication & Address Selection\n" +
                                "- Category & Brand Catalogue Browsing\n" +
                                "- Product Details with Tentative Delivery Date & Related Products\n" +
                                "- Shopping Cart / Basket Management\n" +
                                "- Payment Processing & Gift Points Redemption\n" +
                                "- Order History, Buy It Again, and 48-Hour Order Cancellation")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Applied AI Specialist Capstone Team")
                                .email("capstone-team@example.com"))
                        .license(new License().name("Apache 2.0").url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://127.0.0.1:8080").description("Local Development Server")
                ));
    }
}
