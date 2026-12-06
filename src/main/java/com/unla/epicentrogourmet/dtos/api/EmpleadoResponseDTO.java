package com.unla.epicentrogourmet.dtos.api;

import java.time.LocalDate;

import com.unla.epicentrogourmet.entities.Cajero;
import com.unla.epicentrogourmet.entities.Cocinero;
import com.unla.epicentrogourmet.entities.Staff;

import io.swagger.v3.oas.annotations.media.Schema;

/** Un empleado tal como lo devuelve la API (nunca se expone la entidad). */
@Schema(description = "Empleado de una unidad de venta")
public record EmpleadoResponseDTO(
		@Schema(example = "10") Long id,
		@Schema(example = "Camila") String nombre,
		@Schema(example = "Rossi") String apellido,
		@Schema(example = "40111222") String dni,
		@Schema(example = "camila.rossi@epicentro.test") String email,
		@Schema(description = "Tipo de empleado", example = "COCINERO") TipoEmpleado tipo,
		@Schema(description = "Rol en la cocina o turno, según el tipo", example = "Cocinero ayudante") String detalle,
		@Schema(description = "Nombre comercial de la unidad donde trabaja", example = "Parrilla Don Mario") String unidad,
		@Schema(example = "2026-10-01") LocalDate fechaIngreso) {

	public static EmpleadoResponseDTO de(Staff staff) {
		TipoEmpleado tipo = null;
		String detalle = null;
		if (staff instanceof Cocinero cocinero) {
			tipo = TipoEmpleado.COCINERO;
			detalle = cocinero.getRolCocina().getDescripcion();
		} else if (staff instanceof Cajero cajero) {
			tipo = TipoEmpleado.CAJERO;
			detalle = cajero.getTurno().getDescripcion();
		}
		String unidad = staff.getUnidadVenta() == null ? null : staff.getUnidadVenta().getNombreComercial();
		return new EmpleadoResponseDTO(staff.getId(), staff.getNombre(), staff.getApellido(), staff.getDni(),
				staff.getEmail(), tipo, detalle, unidad, staff.getFechaIngreso());
	}
}
