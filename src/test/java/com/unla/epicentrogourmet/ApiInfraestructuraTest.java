package com.unla.epicentrogourmet;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.unla.epicentrogourmet.controllers.api.SondaApiController;

/**
 * Verifica la base de la API REST (Hito 3) con un controlador de prueba que solo existe en los tests:
 * Swagger, autenticación HTTP Basic, errores en JSON, y que el sitio web siga igual.
 * Corre contra la base cargada con scripts/datos_prueba.sql (usuarios admin y resp.parrilla).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(SondaApiController.class)
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class ApiInfraestructuraTest {

	@Autowired
	private MockMvc mvc;

	// ------------------------------------------------------------------------ Swagger

	@Test
	void swaggerEsPublicoYDocumentaSoloLaApi() throws Exception {
		mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("Epicentro Gourmet - API REST"))
				.andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"))
				.andExpect(jsonPath("$.paths['/api/sonda']").exists())
				.andExpect(jsonPath("$.paths['/admin']").doesNotExist());
		mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
	}

	// ------------------------------------------------------------------------ autenticación

	@Test
	void sinCredencialesDaUn401EnJsonSinElDesafioDelNavegador() throws Exception {
		mvc.perform(get("/api/sonda")).andExpect(status().isUnauthorized())
				.andExpect(header().string("WWW-Authenticate", nullValue()))
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.mensaje").value(containsString("Authorize")));
	}

	@Test
	void conUnaClaveIncorrectaDa401() throws Exception {
		mvc.perform(get("/api/sonda").with(httpBasic("admin", "clave-mala"))).andExpect(status().isUnauthorized());
	}

	@Test
	void conCredencialesValidasElEndpointResponde() throws Exception {
		mvc.perform(get("/api/sonda").with(httpBasic("admin", "admin123"))).andExpect(status().isOk());
		mvc.perform(get("/api/sonda").with(httpBasic("resp.parrilla", "resp123"))).andExpect(status().isOk());
	}

	@Test
	void unRolSinPermisoRecibeUn403EnJson() throws Exception {
		mvc.perform(get("/api/sonda/solo-admin").with(httpBasic("resp.parrilla", "resp123")))
				.andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
		mvc.perform(get("/api/sonda/solo-admin").with(httpBasic("admin", "admin123"))).andExpect(status().isOk());
	}

	@Test
	void elPostNoNecesitaTokenCsrf() throws Exception {
		mvc.perform(post("/api/sonda").with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"Ana\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Ana"));
	}

	// ------------------------------------------------------------------------ errores en JSON

	@Test
	void unaReglaDeNegocioIncumplidaDa400ConElMensaje() throws Exception {
		mvc.perform(get("/api/sonda/negocio").with(httpBasic("admin", "admin123"))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.error").value("Regla de negocio"))
				.andExpect(jsonPath("$.mensaje").value("Regla de negocio incumplida"));
	}

	@Test
	void unCuerpoQueNoCumpleLasValidacionesDa400ConElDetallePorCampo() throws Exception {
		mvc.perform(post("/api/sonda").with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"\"}")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Datos inválidos"))
				.andExpect(jsonPath("$.detalles", hasItem("nombre: El nombre es obligatorio")));
	}

	@Test
	void unJsonMalEscritoDa400() throws Exception {
		mvc.perform(post("/api/sonda").with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON)
				.content("{nombre:")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Cuerpo ilegible"));
	}

	// ------------------------------------------------------------------------ el sitio web no cambia

	@Test
	void elSitioWebSigueExigiendoLoginConFormulario() throws Exception {
		mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
		mvc.perform(get("/login")).andExpect(status().isOk());
	}
}
