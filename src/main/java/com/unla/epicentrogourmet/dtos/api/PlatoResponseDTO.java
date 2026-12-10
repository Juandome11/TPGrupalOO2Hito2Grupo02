package com.unla.epicentrogourmet.dtos.api;

import java.math.BigDecimal;

import com.unla.epicentrogourmet.entities.Plato;

import io.swagger.v3.oas.annotations.media.Schema;

/** Un plato tal como lo devuelve la API (nunca se expone la entidad). */
@Schema(description = "Plato del menú de una unidad de venta")
public record PlatoResponseDTO(
        @Schema(example = "12") Long id,
        @Schema(example = "Choripán") String nombre,
        @Schema(example = "3000") BigDecimal precioVenta,
        @Schema(example = "1200") BigDecimal costoProduccion,
        @Schema(description = "Unidad a la que pertenece", example = "Parrilla Don Mario") String unidad) {

    public static PlatoResponseDTO de(Plato plato) {
        String unidad = plato.getUnidadVenta() == null ? null : plato.getUnidadVenta().getNombreComercial();
        return new PlatoResponseDTO(plato.getId(), plato.getNombre(), plato.getPrecioVenta(),
                plato.getCostoProduccion(), unidad);
    }
}