package com.unla.epicentrogourmet.dtos.api;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.unla.epicentrogourmet.entities.Pedido;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Pedido devuelto por la API")
public record PedidoResponseDTO(
        @Schema(example = "1") Long id,
        @Schema(example = "2026-12-09") LocalDate fecha,
        @Schema(description = "ID del festival", example = "1") Long festivalId,
        @Schema(description = "ID de la unidad de venta", example = "1") Long unidadId,
        @Schema(description = "Total del pedido", example = "4500.00") BigDecimal total) {

    public static PedidoResponseDTO de(Pedido pedido) {
        Long festivalId = pedido.getFestival() == null ? null : pedido.getFestival().getId();
        Long unidadId = pedido.getUnidadVenta() == null ? null : pedido.getUnidadVenta().getId();
        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getFecha(),
                festivalId,
                unidadId,
                pedido.total());
    }
}