package com.unla.epicentrogourmet.dtos.api;

import io.swagger.v3.oas.annotations.media.Schema;

/** Respuesta del POST /api/empleados: el empleado dado de alta y lo que pasó con su usuario. */
@Schema(description = "Resultado del alta de un empleado")
public record EmpleadoAltaResponseDTO(
		@Schema(description = "El empleado dado de alta") EmpleadoResponseDTO empleado,
		@Schema(description = "true si se le envió el mail con su usuario y contraseña", example = "true") boolean mailEnviado,
		@Schema(description = "true si el DNI era de alguien que ya trabajó en un festival terminado: se lo asignó "
				+ "a la unidad conservando su usuario, y no se le envió otro mail", example = "false") boolean reasignado) {
}
