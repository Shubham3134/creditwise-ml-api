package com.shubham.creditwise.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Adds the "Authorize" button for JWT tokens to Swagger UI. */
@Configuration
@OpenAPIDefinition(info = @Info(title = "CreditWise ML API", version = "1.0.0",
        description = "Credit risk prediction and explainable AI with Java, Spring Boot and machine learning"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
