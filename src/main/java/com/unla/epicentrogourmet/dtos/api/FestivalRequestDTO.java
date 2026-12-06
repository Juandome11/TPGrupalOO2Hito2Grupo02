package com.unla.epicentrogourmet.dtos.api;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.unla.epicentrogourmet.dtos.FestivalAltaDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Alta de festival")
public record FestivalRequestDTO(

		@Schema(description = "Nombre del festival", example = "Festival Gastronómico de Verano 2027")
		@NotBlank(message = "El nombre es obligatorio")
		String nombre,

		@Schema(description = "Temporada del año", example = "Verano")
		@NotBlank(message = "La temporada es obligatoria")
		String temporada,

		@Schema(description = "Fecha de inicio (yyyy-MM-dd)", example = "2027-01-10")
		@NotNull(message = "La fecha de inicio es obligatoria")
		LocalDate fechaInicio,

		@Schema(description = "Fecha de fin (yyyy-MM-dd). No puede ser anterior a la de inicio", example = "2027-02-15")
		@NotNull(message = "La fecha de fin es obligatoria")
		LocalDate fechaFin,

		@Schema(description = "Costo por metro cuadrado de superficie (canon)", example = "500")
		@NotNull(message = "El costo por superficie es obligatorio")
		@DecimalMin(value = "0.0", inclusive = false, message = "Debe ser mayor que cero")
		BigDecimal costoPorSuperficie,

		@Schema(description = "Costo de montaje", example = "10")
		@NotNull(message = "El costo por montaje es obligatorio")
		@DecimalMin(value = "0.0", inclusive = false, message = "Debe ser mayor que cero")
		BigDecimal costoPorMontaje,

		@Schema(description = "Plus por electricidad", example = "2000")
		@NotNull(message = "El plus de electricidad es obligatorio")
		@DecimalMin(value = "0.0", message = "No puede ser negativo")
		BigDecimal plusElectricidad,

		@Schema(description = "Sueldo base del personal", example = "100000")
		@NotNull(message = "El sueldo base es obligatorio")
		@DecimalMin(value = "0.0", inclusive = false, message = "Debe ser mayor que cero")
		BigDecimal sueldoBase,

		@Schema(description = "Monto de antigüedad", example = "5000")
		@NotNull(message = "El monto por año de antigüedad es obligatorio")
		@DecimalMin(value = "0.0", message = "No puede ser negativo")
		BigDecimal montoAnioAntiguedad,

		@Schema(description = "Plus para cocineros", example = "150000")
		@NotNull(message = "El plus de cocinero es obligatorio")
		@DecimalMin(value = "0.0", message = "No puede ser negativo")
		BigDecimal plusCocinero,

		@Schema(description = "Plus para cocineros ayudantes", example = "100000")
		@NotNull(message = "El plus de cocinero ayudante es obligatorio")
		@DecimalMin(value = "0.0", message = "No puede ser negativo")
		BigDecimal plusCocineroAyudante,

		@Schema(description = "Plus para lavaplatos", example = "50000")
		@NotNull(message = "El plus de lavaplatos es obligatorio")
		@DecimalMin(value = "0.0", message = "No puede ser negativo")
		BigDecimal plusLavaplatos) {

	public FestivalAltaDTO aFestivalAltaDTO() {
		FestivalAltaDTO dto = new FestivalAltaDTO();
		dto.setNombre(nombre);
		dto.setTemporada(temporada);
		dto.setFechaInicio(fechaInicio);
		dto.setFechaFin(fechaFin);
		dto.setCostoPorSuperficie(costoPorSuperficie);
		dto.setCostoPorMontaje(costoPorMontaje);
		dto.setPlusElectricidad(plusElectricidad);
		dto.setSueldoBase(sueldoBase);
		dto.setMontoAnioAntiguedad(montoAnioAntiguedad);
		dto.setPlusCocinero(plusCocinero);
		dto.setPlusCocineroAyudante(plusCocineroAyudante);
		dto.setPlusLavaplatos(plusLavaplatos);
		return dto;
	}
}
