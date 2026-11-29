package com.merida.tecnm.videogame_store_backend;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Videogame Store API", version = "1.0",
        description = "Business operations require a valid JWT (401). If an authenticated caller requests "
                + "a route excluded by the security policy, access is denied (403)."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class VideogameStoreBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(VideogameStoreBackendApplication.class, args);
	}

}
