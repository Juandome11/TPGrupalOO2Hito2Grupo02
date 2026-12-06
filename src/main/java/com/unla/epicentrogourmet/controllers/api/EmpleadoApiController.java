package com.unla.epicentrogourmet.controllers.api;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unla.epicentrogourmet.dtos.api.ApiErrorDTO;
import com.unla.epicentrogourmet.dtos.api.EmpleadoAltaResponseDTO;
import com.unla.epicentrogourmet.dtos.api.EmpleadoRequestDTO;
import com.unla.epicentrogourmet.dtos.api.EmpleadoResponseDTO;
import com.unla.epicentrogourmet.dtos.api.TipoEmpleado;
import com.unla.epicentrogourmet.helpers.ValidacionHelper;
import com.unla.epicentrogourmet.services.IStaffService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Empleados (cocineros y cajeros) de la unidad de venta del responsable autenticado.
 * Reutiliza StaffService, así valen las mismas reglas que en las pantallas: mayor de edad, DNI y email únicos,
 * baja lógica, envío de mail con las credenciales y reasignación de quien trabajó en un festival anterior.
 */
@RestController
@RequestMapping("/api/empleados")
@PreAuthorize("hasRole('RESPONSABLE')")
@Tag(name = "Empleados", description = "Alta y consulta de los empleados (cocineros y cajeros) de la unidad del "
		+ "responsable autenticado. Solo para usuarios con rol RESPONSABLE (por ejemplo resp.parrilla / resp123).")
public class EmpleadoApiController {

	private final IStaffService staffService;

	public EmpleadoApiController(IStaffService staffService) {
		this.staffService = staffService;
	}

	@PostMapping
	@Operation(summary = "Dar de alta un empleado",
			description = "Crea un cocinero o un cajero en la unidad del responsable autenticado. Se genera un usuario "
					+ "(su email) con una contraseña aleatoria, que se le envía por mail. Si el DNI es de alguien que "
					+ "trabajó en un festival ya terminado, se lo asigna a esta unidad conservando su usuario.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Empleado dado de alta"),
			@ApiResponse(responseCode = "400", description = "Datos inválidos o una regla de negocio no se cumple "
					+ "(menor de edad, DNI o email repetido, falta el rol o el turno...)",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
			@ApiResponse(responseCode = "401", description = "Falta autenticación",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
			@ApiResponse(responseCode = "403", description = "El usuario no es un responsable",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
	})
	public ResponseEntity<EmpleadoAltaResponseDTO> altaEmpleado(@Valid @RequestBody EmpleadoRequestDTO dto,
			Principal principal) {
		IStaffService.ResultadoAlta resultado = staffService.altaEmpleado(principal.getName(), dto.aEmpleadoDTO());
		EmpleadoAltaResponseDTO cuerpo = new EmpleadoAltaResponseDTO(EmpleadoResponseDTO.de(resultado.empleado()),
				resultado.mailEnviado(), resultado.reasignado());
		return ResponseEntity.status(HttpStatus.CREATED).body(cuerpo);
	}

	@GetMapping
	@Operation(summary = "Buscar empleados activos",
			description = "Lista los empleados activos (no dados de baja) de la unidad del responsable autenticado. "
					+ "Los tres filtros son opcionales y se combinan; sin filtros devuelve todos, ordenados por apellido.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Lista de empleados (puede estar vacía)"),
			@ApiResponse(responseCode = "400", description = "Un filtro tiene un valor inválido",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
			@ApiResponse(responseCode = "401", description = "Falta autenticación",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
			@ApiResponse(responseCode = "403", description = "El usuario no es un responsable",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
	})
	public List<EmpleadoResponseDTO> buscarEmpleados(
			@Parameter(description = "Parte del nombre o del apellido, sin distinguir mayúsculas", example = "lucia")
			@RequestParam(required = false) String texto,
			@Parameter(description = "DNI exacto: 7 u 8 dígitos", example = "30444555")
			@RequestParam(required = false) String dni,
			@Parameter(description = "Tipo de empleado")
			@RequestParam(required = false) TipoEmpleado tipo,
			Principal principal) {
		if (dni != null && !dni.isBlank()) {
			ValidacionHelper.validarDni(dni.trim());
		}
		String dniBuscado = dni == null ? null : dni.trim();
		String tipoBuscado = tipo == null ? null : tipo.name();
		return staffService.buscarActivos(principal.getName(), texto, dniBuscado, tipoBuscado).stream()
				.map(EmpleadoResponseDTO::de).toList();
	}
}
