package com.unla.epicentrogourmet.dtos.api;

import io.swagger.v3.oas.annotations.media.Schema;

/** Tipo de empleado de una unidad de venta. En Swagger se muestra como una lista desplegable. */
@Schema(description = "Tipo de empleado")
public enum TipoEmpleado {
	COCINERO,
	CAJERO
}
