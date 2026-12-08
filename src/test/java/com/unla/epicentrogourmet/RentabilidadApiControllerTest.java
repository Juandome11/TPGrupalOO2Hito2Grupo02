package com.unla.epicentrogourmet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unla.epicentrogourmet.entities.Festival;
import com.unla.epicentrogourmet.services.IFestivalService;
import com.unla.epicentrogourmet.services.IUnidadVentaService;

/**
 * Endpoints GET /api/rentabilidad y POST /api/platos contra la base cargada con scripts/datos_prueba.sql.
 * Cada prueba se deshace al terminar.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class RentabilidadApiControllerTest {

    private static final String RENTABILIDAD = "/api/rentabilidad";
    private static final String PLATOS = "/api/platos";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IFestivalService festivalService;

    @Autowired
    private IUnidadVentaService unidadVentaService;

    private RequestPostProcessor admin() {
        return httpBasic("admin", "admin123");
    }

    private RequestPostProcessor parrilla() {
        return httpBasic("resp.parrilla", "resp123");
    }

    /** Id del festival donde está la unidad "Parrilla Don Mario". */
    private Long festivalDeLaParrilla() {
        return festivalService.getAll().stream()
                .filter(f -> unidadVentaService.findByFestival(f.getId()).stream()
                        .anyMatch(u -> u.getNombreComercial().equals("Parrilla Don Mario")))
                .map(Festival::getId).findFirst().orElseThrow();
    }

    private BigDecimal rentabilidadNetaDelPrimero(String json) throws Exception {
        return objectMapper.readTree(json).get(0).get("rentabilidadNeta").decimalValue();
    }

    // ------------------------------------------------------------------------------------------- GET

    @Test
    void laRentabilidadDeLaParrillaCoincideConLaCuentaDelHito2() throws Exception {
        String json = mvc.perform(get(RENTABILIDAD).with(admin()).param("festivalId", festivalDeLaParrilla().toString())
                        .param("unidad", "parrilla")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].unidad").value("Parrilla Don Mario")).andReturn().getResponse()
                .getContentAsString();

        assertThat(rentabilidadNetaDelPrimero(json)).isEqualByComparingTo("-1188700");
    }

    @Test
    void conDesdeYHastaCalculaSoloEseRangoDeFechas() throws Exception {
        String json = mvc.perform(get(RENTABILIDAD).with(admin()).param("festivalId", festivalDeLaParrilla().toString())
                        .param("unidad", "parrilla").param("desde", "2026-09-20").param("hasta", "2026-10-10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1))).andReturn().getResponse()
                .getContentAsString();

        assertThat(rentabilidadNetaDelPrimero(json)).isEqualByComparingTo("-573450");
    }

    @Test
    void unaSolaFechaDa400() throws Exception {
        mvc.perform(get(RENTABILIDAD).with(admin()).param("festivalId", festivalDeLaParrilla().toString())
                .param("desde", "2026-09-20")).andExpect(status().isBadRequest());
    }

    @Test
    void unFestivalQueNoExisteDa404() throws Exception {
        mvc.perform(get(RENTABILIDAD).with(admin()).param("festivalId", "999999")).andExpect(status().isNotFound());
    }

    @Test
    void sinFestivalIdDa400() throws Exception {
        mvc.perform(get(RENTABILIDAD).with(admin())).andExpect(status().isBadRequest());
    }

    @Test
    void laRentabilidadExigeSerAdministrador() throws Exception {
        String festivalId = festivalDeLaParrilla().toString();
        mvc.perform(get(RENTABILIDAD).param("festivalId", festivalId)).andExpect(status().isUnauthorized());
        mvc.perform(get(RENTABILIDAD).with(parrilla()).param("festivalId", festivalId))
                .andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------------------------------------ POST

    @Test
    void altaDeUnPlatoDevuelve201ConElPlatoEnLaUnidadDelResponsable() throws Exception {
        String nombre = "Plato de prueba " + System.nanoTime();
        String cuerpo = "{\"nombre\":\"" + nombre + "\",\"precioVenta\":3000,\"costoProduccion\":1200}";

        mvc.perform(post(PLATOS).with(parrilla()).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value(nombre))
                .andExpect(jsonPath("$.unidad").value("Parrilla Don Mario"));
    }

    @Test
    void unCostoMayorAlPrecioDa400() throws Exception {
        String cuerpo = "{\"nombre\":\"Plato caro\",\"precioVenta\":1000,\"costoProduccion\":2000}";

        mvc.perform(post(PLATOS).with(parrilla()).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El costo de producción no puede superar el precio de venta."));
    }

    @Test
    void sinNombreDa400ConElDetalleDelCampo() throws Exception {
        String cuerpo = "{\"nombre\":\"\",\"precioVenta\":1000,\"costoProduccion\":500}";

        mvc.perform(post(PLATOS).with(parrilla()).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("Datos inválidos"));
    }

    @Test
    void soloUnResponsableDaDeAltaPlatos() throws Exception {
        String cuerpo = "{\"nombre\":\"Plato admin\",\"precioVenta\":3000,\"costoProduccion\":1200}";

        mvc.perform(post(PLATOS).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isUnauthorized());
        mvc.perform(post(PLATOS).with(admin()).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isForbidden());
    }

    @Test
    void swaggerDocumentaLosDosEndpoints() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/rentabilidad'].get.summary")
                        .value("Rentabilidad neta de las unidades de un festival"))
                .andExpect(jsonPath("$.paths['/api/platos'].post.summary").value("Dar de alta un plato"));
    }
}