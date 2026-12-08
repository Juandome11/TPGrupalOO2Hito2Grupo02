package com.unla.epicentrogourmet.dtos.api;

import java.math.BigDecimal;

import com.unla.epicentrogourmet.dtos.PlatoAltaDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/** Cuerpo del POST /api/platos: datos para dar de alta un plato en la unidad del responsable. */
@Schema(description = "Datos para dar de alta un plato en la unidad del responsable autenticado")
public record PlatoRequestDTO(

        @Schema(description = "Nombre del plato", example = "Choripán")
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @Schema(description = "Precio de venta", example = "3000")
        @NotNull(message = "El precio de venta es obligatorio")
        @Positive(message = "El precio de venta debe ser mayor a 0")
        BigDecimal precioVenta,

        @Schema(description = "Costo de producción: lo que cuesta hacer un plato", example = "1200")
        @NotNull(message = "El costo de producción es obligatorio")
        @PositiveOrZero(message = "El costo de producción no puede ser negativo")
        BigDecimal costoProduccion) {

    /** Lo pasa al DTO que ya usa el servicio, así se reutilizan todas sus reglas de negocio. */
    public PlatoAltaDTO aPlatoAltaDTO() {
        PlatoAltaDTO dto = new PlatoAltaDTO();
        dto.setNombre(nombre.trim());
        dto.setPrecioVenta(precioVenta);
        dto.setCostoProduccion(costoProduccion);
        return dto;
    }
}