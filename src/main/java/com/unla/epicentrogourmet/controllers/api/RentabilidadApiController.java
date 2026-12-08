package com.unla.epicentrogourmet.controllers.api;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.unla.epicentrogourmet.dtos.api.ApiErrorDTO;
import com.unla.epicentrogourmet.dtos.api.PlatoRequestDTO;
import com.unla.epicentrogourmet.dtos.api.PlatoResponseDTO;
import com.unla.epicentrogourmet.dtos.api.RentabilidadResponseDTO;
import com.unla.epicentrogourmet.exceptions.NegocioException;
import com.unla.epicentrogourmet.services.IFestivalService;
import com.unla.epicentrogourmet.services.IPlatoService;
import com.unla.epicentrogourmet.services.IRentabilidadService;
import com.unla.epicentrogourmet.services.IUnidadVentaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Rentabilidad y platos. El POST carga platos (con su costo de producción) y el GET calcula la rentabilidad
 * neta de las unidades reutilizando RentabilidadService (casos de uso 3 y 4 del Hito 2).
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Rentabilidad y platos", description = "GET /api/rentabilidad: rentabilidad neta de las unidades de un "
        + "festival (solo ADMIN: admin / admin123). POST /api/platos: alta de un plato en la unidad del "
        + "responsable (solo RESPONSABLE: resp.parrilla / resp123).")
public class RentabilidadApiController {

    private final IRentabilidadService rentabilidadService;
    private final IUnidadVentaService unidadVentaService;
    private final IFestivalService festivalService;
    private final IPlatoService platoService;

    public RentabilidadApiController(IRentabilidadService rentabilidadService, IUnidadVentaService unidadVentaService,
                                     IFestivalService festivalService, IPlatoService platoService) {
        this.rentabilidadService = rentabilidadService;
        this.unidadVentaService = unidadVentaService;
        this.festivalService = festivalService;
        this.platoService = platoService;
    }

    // ------------------------------------------------------------------------------------------- GET

    @GetMapping("/rentabilidad")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Rentabilidad neta de las unidades de un festival",
            description = "Devuelve, por cada unidad del festival: recaudación, costo de los platos, ganancia bruta, "
                    + "sueldos, canon y rentabilidad neta. Si se indican 'desde' y 'hasta', calcula solo ese rango "
                    + "de fechas (sueldos y canon proporcionales a los días). 'unidad' es opcional.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rentabilidad de cada unidad (puede estar vacía)"),
            @ApiResponse(responseCode = "400", description = "Falta festivalId, fechas inválidas, fuera del festival "
                    + "o festival sin costos",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
            @ApiResponse(responseCode = "401", description = "Falta autenticación",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
            @ApiResponse(responseCode = "403", description = "El usuario no es administrador",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
            @ApiResponse(responseCode = "404", description = "No existe el festival",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
    })
    public List<RentabilidadResponseDTO> rentabilidad(
            @Parameter(description = "Id del festival (obligatorio)", example = "1")
            @RequestParam Long festivalId,
            @Parameter(description = "Parte del nombre de la unidad, sin distinguir mayúsculas", example = "parrilla")
            @RequestParam(required = false) String unidad,
            @Parameter(description = "Inicio del rango (yyyy-MM-dd). Va junto con 'hasta'", example = "2026-09-20")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fin del rango (yyyy-MM-dd). Va junto con 'desde'", example = "2026-10-10")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {

        festivalService.findById(festivalId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el festival " + festivalId + "."));
        if ((desde == null) != (hasta == null)) {
            throw new NegocioException("Indicá las dos fechas (desde y hasta) o ninguna.");
        }
        boolean conFechas = desde != null;
        String filtro = unidad == null ? "" : unidad.trim().toLowerCase();

        return unidadVentaService.findByFestival(festivalId).stream()
                .filter(u -> u.getNombreComercial().toLowerCase().contains(filtro))
                .map(u -> conFechas ? rentabilidadService.rentabilidad(u, desde, hasta)
                        : rentabilidadService.rentabilidad(u))
                .map(RentabilidadResponseDTO::de).toList();
    }

    // ------------------------------------------------------------------------------------------ POST

    @PostMapping("/platos")
    @PreAuthorize("hasRole('RESPONSABLE')")
    @Operation(summary = "Dar de alta un plato",
            description = "Agrega un plato al menú de la unidad del responsable autenticado. El costo de producción "
                    + "no puede superar el precio de venta. Ese costo es el que se usa luego en la rentabilidad.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Plato creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida "
                    + "(costo mayor al precio, nombre repetido...)",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
            @ApiResponse(responseCode = "401", description = "Falta autenticación",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
            @ApiResponse(responseCode = "403", description = "El usuario no es un responsable",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
    })
    public ResponseEntity<PlatoResponseDTO> altaPlato(@Valid @RequestBody PlatoRequestDTO dto, Principal principal) {
        PlatoResponseDTO creado = PlatoResponseDTO.de(platoService.alta(principal.getName(), dto.aPlatoAltaDTO()));
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
}