package com.unla.epicentrogourmet;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import com.unla.epicentrogourmet.services.IEmailService;

/**
 * Endpoints de empleados (POST y GET /api/empleados) contra la base cargada con scripts/datos_prueba.sql.
 * Cada prueba se deshace al terminar y el mail está simulado.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class EmpleadoApiControllerTest {

	private static final String URL = "/api/empleados";

	@Autowired
	private MockMvc mvc;

	@MockBean
	private IEmailService emailService;

	private RequestPostProcessor parrilla() {
		return httpBasic("resp.parrilla", "resp123");
	}

	private String cuerpo(String tipo, String extra, String dni, String nacimiento) {
		return "{\"tipo\":\"" + tipo + "\"," + extra + "\"nombre\":\"Camila\",\"apellido\":\"Rossi\",\"dni\":\"" + dni
				+ "\",\"email\":\"camila.rossi@epicentro.test\",\"fechaNacimiento\":\"" + nacimiento
				+ "\",\"fechaIngreso\":\"" + LocalDate.now() + "\"}";
	}

	private MockHttpServletRequestBuilder alta(RequestPostProcessor credenciales, String json) {
		return post(URL).with(credenciales).contentType(MediaType.APPLICATION_JSON).content(json);
	}

	// ------------------------------------------------------------------------------------------ POST

	@Test
	void altaDeUnCocineroDevuelve201ConElEmpleadoYEnviaElMail() throws Exception {
		when(emailService.enviarCredencialesEmpleado(anyString(), anyString(), anyString(), anyString())).thenReturn(true);

		mvc.perform(alta(parrilla(), cuerpo("COCINERO", "\"rolCocina\":\"COCINERO_AYUDANTE\",", "40111222", "1995-05-20")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.empleado.id").isNumber())
				.andExpect(jsonPath("$.empleado.nombre").value("Camila"))
				.andExpect(jsonPath("$.empleado.tipo").value("COCINERO"))
				.andExpect(jsonPath("$.empleado.detalle").value("Cocinero ayudante"))
				.andExpect(jsonPath("$.empleado.unidad").value("Parrilla Don Mario"))
				.andExpect(jsonPath("$.mailEnviado").value(true))
				.andExpect(jsonPath("$.reasignado").value(false));

		verify(emailService).enviarCredencialesEmpleado(eq("camila.rossi@epicentro.test"), anyString(),
				eq("camila.rossi@epicentro.test"), anyString());

		// y después aparece en la búsqueda
		mvc.perform(get(URL).with(parrilla()).param("dni", "40111222")).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].apellido").value("Rossi"));
	}

	@Test
	void altaDeUnCajeroGuardaSuTurno() throws Exception {
		mvc.perform(alta(parrilla(), cuerpo("CAJERO", "\"turno\":\"NOCHE\",", "40111223", "1995-05-20")))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.empleado.tipo").value("CAJERO"))
				.andExpect(jsonPath("$.empleado.detalle").value("Noche"));
	}

	@Test
	void sinLosCamposObligatoriosDa400ConElDetallePorCampo() throws Exception {
		mvc.perform(alta(parrilla(), "{\"tipo\":\"COCINERO\"}")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Datos inválidos"))
				.andExpect(jsonPath("$.detalles", hasItem("nombre: El nombre es obligatorio")))
				.andExpect(jsonPath("$.detalles", hasItem("dni: El DNI es obligatorio")))
				.andExpect(jsonPath("$.detalles", hasItem("fechaNacimiento: La fecha de nacimiento es obligatoria")));
	}

	@Test
	void unTipoQueNoExisteDa400() throws Exception {
		mvc.perform(alta(parrilla(), cuerpo("MOZO", "", "40111222", "1995-05-20"))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Cuerpo ilegible"));
	}

	@Test
	void unCocineroSinRolOUnCajeroSinTurnoDa400() throws Exception {
		mvc.perform(alta(parrilla(), cuerpo("COCINERO", "", "40111222", "1995-05-20"))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value("Elegí el rol en la cocina."));
		mvc.perform(alta(parrilla(), cuerpo("CAJERO", "", "40111222", "1995-05-20"))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value("Elegí el turno del cajero."));
	}

	@Test
	void lasReglasDeNegocioDelServicioTambienValenEnLaApi() throws Exception {
		String rol = "\"rolCocina\":\"LAVAPLATOS\",";
		LocalDate menor = LocalDate.now().minusYears(16);

		mvc.perform(alta(parrilla(), cuerpo("COCINERO", rol, "1234567A", "1995-05-20"))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value(containsString("7 u 8 dígitos")));
		mvc.perform(alta(parrilla(), cuerpo("COCINERO", rol, "40111222", menor.toString()))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value(containsString("mayor de edad")));
		mvc.perform(alta(parrilla(), cuerpo("COCINERO", rol, "30444555", "1995-05-20"))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value(containsString("Ya existe una persona")));
	}

	@Test
	void soloUnResponsableDaDeAltaEmpleados() throws Exception {
		String json = cuerpo("CAJERO", "\"turno\":\"NOCHE\",", "40111223", "1995-05-20");
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isUnauthorized());
		mvc.perform(alta(httpBasic("admin", "admin123"), json)).andExpect(status().isForbidden());
		mvc.perform(alta(httpBasic("lucia.cocina@epicentro.test", "emp123"), json)).andExpect(status().isForbidden());
	}

	// ------------------------------------------------------------------------------------------- GET

	@Test
	void sinFiltrosListaLosEmpleadosActivosDeLaUnidadSinElResponsable() throws Exception {
		mvc.perform(get(URL).with(parrilla())).andExpect(status().isOk())
				.andExpect(jsonPath("$[*].dni", hasItem("30444555"))) // Lucía, cocinera
				.andExpect(jsonPath("$[*].dni", hasItem("33777888"))) // Marcos, cajero
				.andExpect(jsonPath("$[*].dni", not(hasItem("20111222")))) // Mario, el responsable
				.andExpect(jsonPath("$[*].unidad", everyItem(is("Parrilla Don Mario"))));
	}

	@Test
	void filtraPorTexto() throws Exception {
		mvc.perform(get(URL).with(parrilla()).param("texto", "LUC")).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].dni").value("30444555"));
	}

	@Test
	void filtraPorDni() throws Exception {
		mvc.perform(get(URL).with(parrilla()).param("dni", "31555666")).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].nombre").value("Pablo"));
	}

	@Test
	void filtraPorTipo() throws Exception {
		mvc.perform(get(URL).with(parrilla()).param("tipo", "CAJERO")).andExpect(status().isOk())
				.andExpect(jsonPath("$[*].tipo", everyItem(is("CAJERO"))))
				.andExpect(jsonPath("$[*].dni", hasItem("33777888")));
	}

	@Test
	void losTresFiltrosSeCombinan() throws Exception {
		mvc.perform(get(URL).with(parrilla()).param("texto", "pablo").param("dni", "31555666").param("tipo", "COCINERO"))
				.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
		// Pablo es cocinero: como cajero no aparece
		mvc.perform(get(URL).with(parrilla()).param("texto", "pablo").param("tipo", "CAJERO"))
				.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void unResponsableNoVeLosEmpleadosDeOtraUnidad() throws Exception {
		mvc.perform(get(URL).with(httpBasic("resp.dulces", "resp123")).param("texto", "lucia")).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void unFiltroInvalidoDa400() throws Exception {
		mvc.perform(get(URL).with(parrilla()).param("dni", "12.345")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value(containsString("7 u 8 dígitos")));
		mvc.perform(get(URL).with(parrilla()).param("tipo", "MOZO")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Parámetro inválido"));
	}

	@Test
	void laBusquedaExigeSerResponsable() throws Exception {
		mvc.perform(get(URL)).andExpect(status().isUnauthorized());
		mvc.perform(get(URL).with(httpBasic("admin", "admin123"))).andExpect(status().isForbidden());
	}

	@Test
	void swaggerDocumentaLosDosEndpoints() throws Exception {
		mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/empleados'].post.summary").value("Dar de alta un empleado"))
				.andExpect(jsonPath("$.paths['/api/empleados'].get.summary").value("Buscar empleados activos"))
				.andExpect(jsonPath("$.paths['/api/empleados'].get.parameters[*].name", hasItem("texto")))
				.andExpect(jsonPath("$.paths['/api/empleados'].get.parameters[*].name", hasItem("dni")))
				.andExpect(jsonPath("$.paths['/api/empleados'].get.parameters[*].name", hasItem("tipo")));
	}
}
