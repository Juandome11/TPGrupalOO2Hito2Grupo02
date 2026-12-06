package com.unla.epicentrogourmet.dtos.api;

import java.time.LocalDate;

import com.unla.epicentrogourmet.dtos.EmpleadoDTO;
import com.unla.epicentrogourmet.entities.RolCocina;
import com.unla.epicentrogourmet.entities.Turno;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

/** Cuerpo del POST /api/empleados: datos para dar de alta un empleado en la unidad del responsable. */
@Schema(description = "Datos para dar de alta un empleado de la unidad del responsable autenticado")
public record EmpleadoRequestDTO(

		@Schema(description = "Tipo de empleado", example = "COCINERO")
		@NotNull(message = "Elegí el tipo de empleado")
		TipoEmpleado tipo,

		@Schema(description = "Rol en la cocina. Obligatorio si el tipo es COCINERO", example = "COCINERO_AYUDANTE")
		RolCocina rolCocina,

		@Schema(description = "Turno de trabajo. Obligatorio si el tipo es CAJERO", example = "MANANA")
		Turno turno,

		@Schema(description = "Nombre", example = "Camila")
		@NotBlank(message = "El nombre es obligatorio")
		String nombre,

		@Schema(description = "Apellido", example = "Rossi")
		@NotBlank(message = "El apellido es obligatorio")
		String apellido,

		@Schema(description = "DNI: 7 u 8 dígitos, solo números", example = "40111222")
		@NotBlank(message = "El DNI es obligatorio")
		String dni,

		@Schema(description = "Email: es el usuario con el que va a ingresar al sistema", example = "camila.rossi@epicentro.test")
		@NotBlank(message = "El email es obligatorio")
		@Email(message = "El email no es válido")
		String email,

		@Schema(description = "Fecha de nacimiento (yyyy-MM-dd). Tiene que ser mayor de edad", example = "1995-05-20")
		@NotNull(message = "La fecha de nacimiento es obligatoria")
		@Past(message = "La fecha de nacimiento debe ser pasada")
		LocalDate fechaNacimiento,

		@Schema(description = "Fecha de ingreso (yyyy-MM-dd). No puede ser futura", example = "2026-10-01")
		@NotNull(message = "La fecha de ingreso es obligatoria")
		LocalDate fechaIngreso) {

	/** Lo pasa al DTO que ya usa el servicio, así se reutilizan todas sus reglas de negocio. */
	public EmpleadoDTO aEmpleadoDTO() {
		EmpleadoDTO dto = new EmpleadoDTO();
		dto.setTipo(tipo.name());
		dto.setRolCocina(rolCocina);
		dto.setTurno(turno);
		dto.setNombre(nombre.trim());
		dto.setApellido(apellido.trim());
		dto.setDni(dni.trim());
		dto.setEmail(email.trim());
		dto.setFechaNacimiento(fechaNacimiento);
		dto.setFechaIngreso(fechaIngreso);
		return dto;
	}
}
