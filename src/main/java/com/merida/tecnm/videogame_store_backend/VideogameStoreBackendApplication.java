package com.merida.tecnm.videogame_store_backend;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Videogame Store API", version = "1.0",
        description = "Business operations require a valid JWT (401)."
                + "\n\n### HTTP 403 Forbidden\n\n" + VideogameStoreBackendApplication.FORBIDDEN_DESCRIPTION))
@ApiResponse(responseCode = "403", description = VideogameStoreBackendApplication.FORBIDDEN_DESCRIPTION)
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class VideogameStoreBackendApplication {

	static final String FORBIDDEN_DESCRIPTION = "An authenticated request to a route excluded by the security "
			+ "policy is denied. For example, GET /auth/login with a valid Bearer JWT returns 403.";

	public static void main(String[] args) {
		SpringApplication.run(VideogameStoreBackendApplication.class, args);
	}

	@Bean
	OpenApiCustomizer documentForbiddenResponse() {
		ApiResponse response = VideogameStoreBackendApplication.class.getAnnotation(ApiResponse.class);
		return openApi -> openApi.getComponents().addResponses(response.responseCode(),
				new io.swagger.v3.oas.models.responses.ApiResponse().description(response.description()));
	}

}
