package com.unla.epicentrogourmet.dtos.api;

import java.time.LocalDate;

import com.unla.epicentrogourmet.dtos.RegistroUnidadResponsableDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar una unidad de venta junto con su responsable y usuario")
public record UnidadVentaRequestDTO(
        @Schema(description = "Identificador del festival", example = "1") @NotNull Long festivalId,
        @Schema(description = "Tipo: FOOD_TRUCK o DESARMABLE", example = "FOOD_TRUCK") @NotBlank String tipo,
        @Schema(description = "Nombre comercial", example = "Parrilla El Encuentro") @NotBlank String nombreComercial,
        @Schema(description = "Superficie en metros cuadrados", example = "18.5") @NotNull @Positive Double superficie,
        @Schema(description = "Código único de la unidad", example = "FT-1234567") @NotBlank @Size(min=10,max=10) String codigo,
        @Schema(description = "Patente. Obligatoria para FOOD_TRUCK", example = "AB123CD") String patente,
        @Schema(description = "Indica si requiere conexión eléctrica", example = "true") boolean requiereConexionElectrica,
        @Schema(description = "Cantidad de carpas. Obligatoria para DESARMABLE", example = "3") @Positive Integer cantCarpas,
        @Schema(description = "Tiempo de montaje en minutos. Obligatorio para DESARMABLE", example = "45") @Positive Integer tiempoMontaje,
        @Schema(description = "Nombre del responsable", example = "Juan") @NotBlank String nombre,
        @Schema(description = "Apellido del responsable", example = "Pérez") @NotBlank String apellido,
        @Schema(description = "DNI del responsable", example = "30444555") @NotBlank String dni,
        @Schema(description = "Email del responsable", example = "juan.perez@mail.com") @NotBlank @Email String email,
        @Schema(description = "Fecha de nacimiento (yyyy-MM-dd)", example = "1990-05-20") @NotNull @Past LocalDate fechaNacimiento,
        @Schema(description = "Nombre de usuario", example = "juan.perez") @NotBlank @Size(min=4,max=100) String username,
        @Schema(description = "Contraseña (mínimo 6 caracteres)", example = "clave123") @NotBlank @Size(min=6,max=50) String password) {

    public RegistroUnidadResponsableDTO aRegistroDTO() {
        RegistroUnidadResponsableDTO dto = new RegistroUnidadResponsableDTO();
        dto.setFestivalId(festivalId); dto.setTipo(tipo); dto.setNombreComercial(nombreComercial);
        dto.setSuperficie(superficie); dto.setCodigo(codigo); dto.setPatente(patente);
        dto.setRequiereConexionElectrica(requiereConexionElectrica); dto.setCantCarpas(cantCarpas);
        dto.setTiempoMontaje(tiempoMontaje); dto.setNombre(nombre); dto.setApellido(apellido);
        dto.setDni(dni); dto.setEmail(email); dto.setFechaNacimiento(fechaNacimiento);
        dto.setUsername(username); dto.setPassword(password);
        return dto;
    }
}
