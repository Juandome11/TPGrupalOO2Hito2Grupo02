package com.unla.epicentrogourmet.controllers.api;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unla.epicentrogourmet.dtos.api.ApiErrorDTO;
import com.unla.epicentrogourmet.dtos.api.FestivalRequestDTO;
import com.unla.epicentrogourmet.dtos.api.FestivalResponseDTO;
import com.unla.epicentrogourmet.entities.Festival;
import com.unla.epicentrogourmet.services.IFestivalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/*Solo los usuarios Administradores pueden dar el alta */
@RestController
@RequestMapping("/api/festivales")
@Tag(name = "Festivales", description = "Alta y consulta de festivales gastronómicos con sus costos. "
		+ "El alta es solo para ADMIN (admin / admin123); la consulta la puede hacer cualquier usuario autenticado.")
public class FestivalApiController {

	private final IFestivalService festivalService;

	public FestivalApiController(IFestivalService festivalService) {
		this.festivalService = festivalService;
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Crear un festival",
			description = "Da de alta un festival con sus costos (canon y haberes). Las fechas van como yyyy-MM-dd "
					+ "y la de fin no puede ser anterior a la de inicio.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Festival creado"),
			@ApiResponse(responseCode = "400", description = "Datos inválidos o fecha de fin anterior a la de inicio",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
			@ApiResponse(responseCode = "401", description = "Falta autenticación",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
			@ApiResponse(responseCode = "403", description = "El usuario no es administrador",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
	})
	public ResponseEntity<FestivalResponseDTO> crear(@Valid @RequestBody FestivalRequestDTO dto) {
		Festival creado = festivalService.crear(dto.aFestivalAltaDTO());
		return ResponseEntity.created(URI.create("/api/festivales/" + creado.getId()))
				.body(FestivalResponseDTO.de(creado));
	}

	@GetMapping
	@Operation(summary = "Buscar festivales",
			description = "Filtros opcionales y se combinan; sin filtros devuelve todos los festivales, "
					+ "ordenados por fecha de inicio. Con 'desde' y/o 'hasta' trae los festivales que se "
					+ "superponen con ese rango de fechas.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Lista de festivales (puede estar vacía)"),
			@ApiResponse(responseCode = "400", description = "fecha con formato no valido",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
			@ApiResponse(responseCode = "401", description = "Falta autenticación",
					content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
	})
	public List<FestivalResponseDTO> buscar(
			@Parameter(description = "Parte del nombre, sin distinguir mayúsculas", example = "Verano")
			@RequestParam(required = false) String nombre,
			@Parameter(description = "Temporada exacta, sin distinguir mayúsculas", example = "Verano")
			@RequestParam(required = false) String temporada,
			@Parameter(description = "Festivales que terminan en esta fecha o después (yyyy-MM-dd)", example = "2026-12-01")
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@Parameter(description = "Festivales que empiezan en esta fecha o antes (yyyy-MM-dd)", example = "2027-03-31")
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
		return festivalService.buscar(nombre, temporada, desde, hasta).stream().map(FestivalResponseDTO::de).toList();
	}
}
