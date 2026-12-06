package com.unla.epicentrogourmet.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Swagger (OpenAPI): documenta la API REST y permite probar cada endpoint desde el navegador.
 * Interfaz: /swagger-ui/index.html - Definición en JSON: /v3/api-docs.
 */
@Configuration
public class OpenApiConfiguration {

	public static final String ESQUEMA_BASIC = "basicAuth";

	@Bean
	OpenAPI epicentroGourmetOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("Epicentro Gourmet - API REST")
						.version("1.0")
						.description("API del sistema de gestión de festivales gastronómicos (Hito 3). "
								+ "Para probar un endpoint: tocá Authorize, ingresá un usuario del sistema "
								+ "(por ejemplo admin / admin123) y usá Try it out."))
				.components(new Components().addSecuritySchemes(ESQUEMA_BASIC, new SecurityScheme()
						.type(SecurityScheme.Type.HTTP)
						.scheme("basic")
						.description("Usuario y contraseña del sistema (HTTP Basic).")))
				.addSecurityItem(new SecurityRequirement().addList(ESQUEMA_BASIC));
	}
}
