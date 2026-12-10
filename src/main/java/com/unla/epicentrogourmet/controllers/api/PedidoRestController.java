package com.unla.epicentrogourmet.controllers.api;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unla.epicentrogourmet.dtos.PedidoDTO;
import com.unla.epicentrogourmet.dtos.api.PedidoResponseDTO;
import com.unla.epicentrogourmet.services.implementation.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "API REST para gestión y consulta de pedidos")
public class PedidoRestController {

    private final PedidoService pedidoService;

    public PedidoRestController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo pedido")
    public ResponseEntity<String> crearPedido(@RequestBody PedidoDTO pedidoDTO) {
        pedidoService.registrarPedido(pedidoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body("Pedido registrado correctamente");
    }

    @GetMapping
    @Operation(summary = "Buscar pedidos por fecha, festival y unidad de venta")
    public ResponseEntity<List<PedidoResponseDTO>> obtenerPedidos(
            @Parameter(description = "Fecha del pedido (yyyy-MM-dd)", example = "2026-12-09")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @Parameter(description = "ID del festival", example = "1")
            @RequestParam(required = false) Long festivalId,
            @Parameter(description = "ID de la unidad de venta", example = "1")
            @RequestParam(required = false) Long unidadId) {

        List<PedidoResponseDTO> pedidos = pedidoService.buscarPedidos(fecha, festivalId, unidadId);
        return ResponseEntity.ok(pedidos);
    }
}