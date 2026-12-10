package com.unla.epicentrogourmet.controllers.api;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unla.epicentrogourmet.dtos.api.ApiErrorDTO;
import com.unla.epicentrogourmet.dtos.api.UnidadVentaRequestDTO;
import com.unla.epicentrogourmet.dtos.api.UnidadVentaResponseDTO;
import com.unla.epicentrogourmet.entities.UnidadVenta;
import com.unla.epicentrogourmet.services.IUnidadVentaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/unidades-venta")
@Tag(name = "Unidades de venta", description = "Alta y consulta de Food Trucks y Puestos Desarmables.")
public class UnidadVentaApiController {

    private final IUnidadVentaService unidadVentaService;

    public UnidadVentaApiController(IUnidadVentaService unidadVentaService) {
        this.unidadVentaService = unidadVentaService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Registrar una unidad de venta", description = "Registra un Food Truck o Puesto Desarmable " +
            "junto con su responsable y credenciales. El festival debe estar vigente. Tipo: FOOD_TRUCK o DESARMABLE.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Unidad de venta creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida", content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
            @ApiResponse(responseCode = "401", description = "Falta autenticación", content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
            @ApiResponse(responseCode = "403", description = "El usuario no es administrador", content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
    })
    public ResponseEntity<UnidadVentaResponseDTO> crear(@Valid @RequestBody UnidadVentaRequestDTO dto) {
        UnidadVenta creada = unidadVentaService.registrarConResponsable(dto.aRegistroDTO());
        return ResponseEntity.created(URI.create("/api/unidades-venta/" + creada.getId()))
                .body(UnidadVentaResponseDTO.de(creada));
    }

    @GetMapping
    @Operation(summary = "Buscar unidades de venta", description = "Los cuatro filtros son opcionales y se combinan. " +
            "Sin filtros devuelve todas las unidades, ordenadas por nombre comercial.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de unidades de venta (puede estar vacía)"),
            @ApiResponse(responseCode = "400", description = "Tipo de unidad inválido", content = @Content(schema = @Schema(implementation = ApiErrorDTO.class))),
            @ApiResponse(responseCode = "401", description = "Falta autenticación", content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
    })
    public List<UnidadVentaResponseDTO> buscar(
            @Parameter(description = "Parte del nombre comercial", example = "Parrilla")
            @RequestParam(required = false) String nombre,
            @Parameter(description = "Código exacto de la unidad", example = "FT-1234567")
            @RequestParam(required = false) String codigo,
            @Parameter(description = "Identificador del festival", example = "1")
            @RequestParam(required = false) Long festivalId,
            @Parameter(description = "Tipo: FOOD_TRUCK o DESARMABLE", example = "FOOD_TRUCK")
            @RequestParam(required = false) String tipo) {
        return unidadVentaService.buscar(nombre, codigo, festivalId, tipo).stream()
                .map(UnidadVentaResponseDTO::de).toList();
    }
}
