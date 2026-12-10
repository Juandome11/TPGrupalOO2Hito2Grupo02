package com.unla.epicentrogourmet.dtos.api;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.unla.epicentrogourmet.entities.Costo;
import com.unla.epicentrogourmet.entities.Festival;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "Festival gastronómico con sus costos")
public record FestivalResponseDTO(
		@Schema(example = "4") Long id,
		@Schema(example = "Festival Gastronómico de Verano 2027") String nombre,
		@Schema(example = "Verano") String temporada,
		@Schema(example = "2027-01-10") LocalDate fechaInicio,
		@Schema(example = "2027-02-15") LocalDate fechaFin,
		@Schema(description = "Duración en días, contando el primero y el último", example = "37") long duracionDias,
		@Schema(description = "Costos configurados para el festival") CostoResponseDTO costo) {

	
	@Schema(description = "Cálculo del festival (canon y liquidación de haberes)")
	public record CostoResponseDTO(
			@Schema(example = "500") BigDecimal costoPorSuperficie,
			@Schema(example = "10") BigDecimal costoPorMontaje,
			@Schema(example = "2000") BigDecimal plusElectricidad,
			@Schema(example = "100000") BigDecimal sueldoBase,
			@Schema(example = "5000") BigDecimal montoAnioAntiguedad,
			@Schema(example = "150000") BigDecimal plusCocinero,
			@Schema(example = "100000") BigDecimal plusCocineroAyudante,
			@Schema(example = "50000") BigDecimal plusLavaplatos) {

		public static CostoResponseDTO de(Costo costo) {
			if (costo == null) {
				return null;
			}
			return new CostoResponseDTO(costo.getCostoPorSuperficie(), costo.getCostoPorMontaje(),
					costo.getPlusElectricidad(), costo.getSueldoBase(), costo.getMontoAnioAntiguedad(),
					costo.getPlusCocinero(), costo.getPlusCocineroAyudante(), costo.getPlusLavaplatos());
		}
	}

	public static FestivalResponseDTO de(Festival festival) {
		return new FestivalResponseDTO(festival.getId(), festival.getNombre(), festival.getTemporada(),
				festival.getFechaInicio(), festival.getFechaFin(), festival.getDuracionDias(),
				CostoResponseDTO.de(festival.getCosto()));
	}
}
