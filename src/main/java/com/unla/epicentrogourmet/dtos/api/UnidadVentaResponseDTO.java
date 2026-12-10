package com.unla.epicentrogourmet.dtos.api;

import io.swagger.v3.oas.annotations.media.Schema;
import com.unla.epicentrogourmet.entities.Desarmable;
import com.unla.epicentrogourmet.entities.FoodTrack;
import com.unla.epicentrogourmet.entities.UnidadVenta;

@Schema(description = "Unidad de venta registrada")
public record UnidadVentaResponseDTO(
        @Schema(example = "12") Long id,
        @Schema(example = "Parrilla El Encuentro") String nombreComercial,
        @Schema(example = "18.5") double superficie,
        @Schema(example = "FT-1234567") String codigo,
        @Schema(example = "FOOD_TRUCK") String tipo,
        @Schema(example = "1") Long festivalId,
        @Schema(example = "Festival Gastronómico de Verano") String festival,
        @Schema(description = "Patente, solo para Food Truck", example = "AB123CD") String patente,
        @Schema(description = "Requiere electricidad, solo para Food Truck", example = "true") Boolean requiereConexionElectrica,
        @Schema(description = "Cantidad de carpas, solo para Desarmable", example = "3") Integer cantCarpas,
        @Schema(description = "Tiempo de montaje en minutos, solo para Desarmable", example = "45") Integer tiempoMontaje) {

    public static UnidadVentaResponseDTO de(UnidadVenta u) {
        String tipo = u instanceof FoodTrack ? "FOOD_TRUCK" : "DESARMABLE";
        String patente = u instanceof FoodTrack f ? f.getPatente() : null;
        Boolean electricidad = u instanceof FoodTrack f ? f.isRequiereConexionElectrica() : null;
        Integer carpas = u instanceof Desarmable d ? d.getCantCarpas() : null;
        Integer montaje = u instanceof Desarmable d ? d.getTiempoMontaje() : null;
        return new UnidadVentaResponseDTO(u.getId(), u.getNombreComercial(), u.getSuperficie(), u.getCodigo(), tipo,
                u.getFestival().getId(), u.getFestival().getNombre(), patente, electricidad, carpas, montaje);
    }
}
