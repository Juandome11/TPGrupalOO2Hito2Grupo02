package com.unla.epicentrogourmet.dtos.api;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.unla.epicentrogourmet.dtos.ReporteRentabilidadDTO;

import io.swagger.v3.oas.annotations.media.Schema;

/** Rentabilidad de una unidad tal como la devuelve la API. */
@Schema(description = "Rentabilidad neta de una unidad de venta en un festival (o en un rango de fechas)")
public record RentabilidadResponseDTO(
        @Schema(example = "Festival Gastronómico de Primavera") String festival,
        @Schema(example = "Parrilla Don Mario") String unidad,
        @Schema(example = "2026-09-20") LocalDate desde,
        @Schema(example = "2026-10-10") LocalDate hasta,
        @Schema(description = "Total vendido (cantidad × precio de venta)", example = "68000") BigDecimal recaudacion,
        @Schema(description = "Costo de los platos vendidos (cantidad × costo de producción)", example = "26200") BigDecimal costoPlatos,
        @Schema(description = "Recaudación − costo de los platos", example = "41800") BigDecimal gananciaBruta,
        @Schema(description = "Sueldos del personal de la unidad", example = "1222500") BigDecimal sueldos,
        @Schema(description = "Canon de la unidad", example = "8000") BigDecimal canon,
        @Schema(description = "Ganancia bruta − sueldos − canon. Puede ser negativa", example = "-1188700") BigDecimal rentabilidadNeta) {

    public static RentabilidadResponseDTO de(ReporteRentabilidadDTO r) {
        return new RentabilidadResponseDTO(r.getFestivalNombre(), r.getUnidadNombre(), r.getDesde(), r.getHasta(),
                r.getRecaudacion(), r.getCostoPlatos(), r.getGananciaBruta(), r.getSueldos(), r.getCanon(),
                r.getRentabilidadNeta());
    }
}