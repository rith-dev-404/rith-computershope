package com.rith.java.developer.rith_computershope.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;

@Configuration
@OpenAPIDefinition(
		info = @Info(
				title = "Rith Computer Shop API",
				version = "1.0",
				description = "REST API for Rith Computer Shop Management System with JWT authentication"
		),
		security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
		name = "bearerAuth",
		type = SecuritySchemeType.HTTP,
		scheme = "bearer",
		bearerFormat = "JWT",
		description = "Enter the JWT token returned by POST /auth/login (Swagger adds the 'Bearer ' prefix automatically)"
)
public class OpenApiConfig {
}
