package com.unla.epicentrogourmet.dtos.api;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/** Formato único de error de la API: lo devuelven todos los endpoints cuando algo sale mal. */
@Schema(description = "Error de la API")
public record ApiErrorDTO(
		@Schema(description = "Código HTTP", example = "400") int status,
		@Schema(description = "Tipo de error", example = "Datos inválidos") String error,
		@Schema(description = "Explicación para el usuario", example = "El DNI debe tener 7 u 8 dígitos.") String mensaje,
		@Schema(description = "Detalle por campo, cuando hay varios errores de validación") List<String> detalles,
		@Schema(description = "Momento del error") LocalDateTime fecha) {

	public static ApiErrorDTO de(int status, String error, String mensaje) {
		return new ApiErrorDTO(status, error, mensaje, List.of(), LocalDateTime.now());
	}

	public static ApiErrorDTO de(int status, String error, String mensaje, List<String> detalles) {
		return new ApiErrorDTO(status, error, mensaje, detalles, LocalDateTime.now());
	}
}
