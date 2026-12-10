package com.unla.epicentrogourmet;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class FestivalApiControllerTest {

	private static final String URL = "/api/festivales";

	private static final String COSTOS = "\"costoPorSuperficie\":500,\"costoPorMontaje\":10,\"plusElectricidad\":2000,"
			+ "\"sueldoBase\":100000,\"montoAnioAntiguedad\":5000,\"plusCocinero\":150000,"
			+ "\"plusCocineroAyudante\":100000,\"plusLavaplatos\":50000";

	@Autowired
	private MockMvc mvc;

	private RequestPostProcessor admin() {
		return httpBasic("admin", "admin123");
	}

	private String cuerpo(String inicio, String fin) {
		return "{\"nombre\":\"Festival de Verano 2027\",\"temporada\":\"Verano\",\"fechaInicio\":\"" + inicio
				+ "\",\"fechaFin\":\"" + fin + "\"," + COSTOS + "}";
	}

	private MockHttpServletRequestBuilder alta(RequestPostProcessor credenciales, String json) {
		return post(URL).with(credenciales).contentType(MediaType.APPLICATION_JSON).content(json);
	}

	/*Metiodo POST */

	@Test
	void altaDeUnFestivalDevuelve201ConElFestivalYSusCostos() throws Exception {
		mvc.perform(alta(admin(), cuerpo("2027-01-10", "2027-02-15"))).andExpect(status().isCreated())
				.andExpect(header().string("Location", containsString("/api/festivales/")))
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.nombre").value("Festival de Verano 2027"))
				.andExpect(jsonPath("$.temporada").value("Verano"))
				.andExpect(jsonPath("$.fechaInicio").value("2027-01-10"))
				.andExpect(jsonPath("$.fechaFin").value("2027-02-15"))
				.andExpect(jsonPath("$.duracionDias").value(37))
				.andExpect(jsonPath("$.costo.costoPorSuperficie").value(500))
				.andExpect(jsonPath("$.costo.sueldoBase").value(100000));

		mvc.perform(get(URL).with(admin()).param("nombre", "verano 2027")).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].fechaInicio").value("2027-01-10"));
	}

	@Test
	void sinLosCamposObligatoriosDa400ConElDetallePorCampo() throws Exception {
		mvc.perform(alta(admin(), "{\"nombre\":\"\"}")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Datos inválidos"))
				.andExpect(jsonPath("$.detalles", hasItem("nombre: El nombre es obligatorio")))
				.andExpect(jsonPath("$.detalles", hasItem("temporada: La temporada es obligatoria")))
				.andExpect(jsonPath("$.detalles", hasItem("fechaInicio: La fecha de inicio es obligatoria")))
				.andExpect(jsonPath("$.detalles", hasItem("sueldoBase: El sueldo base es obligatorio")));
	}

	@Test
	void unCostoEnCeroODeSignoNegativoDa400() throws Exception {
		String json = cuerpo("2027-01-10", "2027-02-15").replace("\"costoPorSuperficie\":500",
				"\"costoPorSuperficie\":0");
		mvc.perform(alta(admin(), json)).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detalles", hasItem("costoPorSuperficie: Debe ser mayor que cero")));
	}

	@Test
	void unaFechaDeFinAnteriorALaDeInicioDa400ConElMensajeDeNegocio() throws Exception {
		mvc.perform(alta(admin(), cuerpo("2027-02-15", "2027-01-10"))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Regla de negocio"))
				.andExpect(jsonPath("$.mensaje").value(containsString("fecha de fin")));
	}

	@Test
	void unaFechaMalEscritaDa400() throws Exception {
		mvc.perform(alta(admin(), cuerpo("10/01/2027", "2027-02-15"))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Cuerpo ilegible"));
	}

	@Test
	void soloUnAdministradorDaDeAltaFestivales() throws Exception {
		String json = cuerpo("2027-01-10", "2027-02-15");
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isUnauthorized());
		mvc.perform(alta(httpBasic("resp.parrilla", "resp123"), json)).andExpect(status().isForbidden());
		mvc.perform(alta(httpBasic("lucia.cocina@epicentro.test", "emp123"), json)).andExpect(status().isForbidden());
	}

	/*Unico metodo get con variables opcionales */

	@Test
	void sinFiltrosListaTodosLosFestivalesOrdenadosPorFechaDeInicio() throws Exception {
		mvc.perform(get(URL).with(admin())).andExpect(status().isOk())
				.andExpect(jsonPath("$[*].nombre", hasItem("Feria del Otono")))
				.andExpect(jsonPath("$[*].nombre", hasItem("Sabores de Verano")))
				.andExpect(jsonPath("$[*].nombre", hasItem("Festival Gastronomico de Primavera")))
				.andExpect(jsonPath("$[0].fechaInicio").value("2026-03-10"))
				.andExpect(jsonPath("$[0].costo.sueldoBase").value(100000));
	}

	@Test
	void filtraPorNombreSinDistinguirMayusculas() throws Exception {
		mvc.perform(get(URL).with(admin()).param("nombre", "SABORES")).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].temporada").value("Verano"));
	}

	@Test
	void filtraPorTemporada() throws Exception {
		mvc.perform(get(URL).with(admin()).param("temporada", "primavera")).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].id").value(1));
	}

	@Test
	void filtraPorFechaDesde() throws Exception {
		// Primavera termina el 31/10 y Otoño ya terminó: solo queda Verano
		mvc.perform(get(URL).with(admin()).param("desde", "2026-11-01")).andExpect(status().isOk())
				.andExpect(jsonPath("$[*].nombre", hasItem("Sabores de Verano")))
				.andExpect(jsonPath("$[*].nombre", not(hasItem("Feria del Otono"))))
				.andExpect(jsonPath("$[*].nombre", not(hasItem("Festival Gastronomico de Primavera"))));
	}

	@Test
	void filtraPorFechaHasta() throws Exception {
		mvc.perform(get(URL).with(admin()).param("hasta", "2026-04-30")).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].nombre").value("Feria del Otono"));
	}

	@Test
	void unRangoDeFechasTraeLosFestivalesQueSeSuperponen() throws Exception {
		mvc.perform(get(URL).with(admin()).param("desde", "2026-10-15").param("hasta", "2026-12-10"))
				.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].nombre").value("Festival Gastronomico de Primavera"))
				.andExpect(jsonPath("$[1].nombre").value("Sabores de Verano"));
	}

	@Test
	void losFiltrosSeCombinan() throws Exception {
		mvc.perform(get(URL).with(admin()).param("nombre", "sabores").param("temporada", "Verano")
				.param("desde", "2026-12-01").param("hasta", "2026-12-31")).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].id").value(2));
		// Sabores es de verano: con otra temporada no aparece
		mvc.perform(get(URL).with(admin()).param("nombre", "sabores").param("temporada", "Otono"))
				.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void unFiltroInvalidoDa400() throws Exception {
		mvc.perform(get(URL).with(admin()).param("desde", "2026-13-45")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Parámetro inválido"));
		mvc.perform(get(URL).with(admin()).param("desde", "2026-12-31").param("hasta", "2026-12-01"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("Regla de negocio"))
				.andExpect(jsonPath("$.mensaje").value(containsString("hasta")));
	}

	@Test
	void laBusquedaExigeAutenticacionPeroNoUnRolEspecifico() throws Exception {
		mvc.perform(get(URL)).andExpect(status().isUnauthorized());
		mvc.perform(get(URL).with(httpBasic("resp.parrilla", "resp123"))).andExpect(status().isOk());
	}

	@Test
	void swaggerDocumentaLosDosEndpoints() throws Exception {
		mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/festivales'].post.summary").value("Crear un festival"))
				.andExpect(jsonPath("$.paths['/api/festivales'].get.summary").value("Buscar festivales"))
				.andExpect(jsonPath("$.paths['/api/festivales'].get.parameters[*].name", hasItem("nombre")))
				.andExpect(jsonPath("$.paths['/api/festivales'].get.parameters[*].name", hasItem("temporada")))
				.andExpect(jsonPath("$.paths['/api/festivales'].get.parameters[*].name", hasItem("desde")))
				.andExpect(jsonPath("$.paths['/api/festivales'].get.parameters[*].name", hasItem("hasta")));
	}
}
