package com.unla.epicentrogourmet.controllers.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import com.unla.epicentrogourmet.dtos.api.ApiErrorDTO;
import com.unla.epicentrogourmet.exceptions.NegocioException;

import jakarta.validation.ConstraintViolationException;

/**
 * Convierte los errores de los controladores REST en JSON con un formato único (ApiErrorDTO).
 * Alcanza solo a los controladores del paquete controllers.api. No hay un handler genérico a propósito:
 * los errores de permisos (403) los resuelve Spring Security.
 */
@RestControllerAdvice(basePackages = "com.unla.epicentrogourmet.controllers.api")
public class ApiExceptionHandler {

	/** Una regla de negocio no se cumplió (DNI repetido, fecha inválida, etc.). */
	@ExceptionHandler(NegocioException.class)
	public ResponseEntity<ApiErrorDTO> negocio(NegocioException e) {
		return respuesta(HttpStatus.BAD_REQUEST, "Regla de negocio", e.getMessage(), List.of());
	}

	/** Falló una validación del cuerpo (@Valid): obligatorios, formatos, rangos. */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorDTO> cuerpoInvalido(MethodArgumentNotValidException e) {
		List<String> detalles = e.getBindingResult().getFieldErrors().stream()
				.map(f -> f.getField() + ": " + f.getDefaultMessage()).sorted().toList();
		return respuesta(HttpStatus.BAD_REQUEST, "Datos inválidos", "Hay datos que no cumplen las validaciones.",
				detalles);
	}

	/** Falló una validación de un parámetro (@Validated en el controlador). */
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiErrorDTO> parametroInvalido(ConstraintViolationException e) {
		List<String> detalles = e.getConstraintViolations().stream()
				.map(v -> v.getPropertyPath() + ": " + v.getMessage()).sorted().toList();
		return respuesta(HttpStatus.BAD_REQUEST, "Datos inválidos", "Hay parámetros que no cumplen las validaciones.",
				detalles);
	}

	/** El JSON está mal escrito o un campo tiene un tipo incorrecto (por ejemplo, una fecha que no es yyyy-MM-dd). */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorDTO> jsonIlegible(HttpMessageNotReadableException e) {
		return respuesta(HttpStatus.BAD_REQUEST, "Cuerpo ilegible",
				"El cuerpo no es un JSON válido o algún campo tiene un tipo incorrecto (las fechas van como yyyy-MM-dd).",
				List.of());
	}

	/** Un parámetro de la URL tiene un valor que no se puede interpretar (fecha mal escrita, texto donde va un número). */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiErrorDTO> parametroConTipoIncorrecto(MethodArgumentTypeMismatchException e) {
		return respuesta(HttpStatus.BAD_REQUEST, "Parámetro inválido",
				"El parámetro '" + e.getName() + "' tiene un valor incorrecto: " + e.getValue(), List.of());
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiErrorDTO> parametroFaltante(MissingServletRequestParameterException e) {
		return respuesta(HttpStatus.BAD_REQUEST, "Falta un parámetro",
				"Falta el parámetro obligatorio '" + e.getParameterName() + "'.", List.of());
	}

	/** Para que un controlador pueda lanzar, por ejemplo, new ResponseStatusException(HttpStatus.NOT_FOUND, "..."). */
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ApiErrorDTO> conEstado(ResponseStatusException e) {
		HttpStatus status = HttpStatus.valueOf(e.getStatusCode().value());
		String mensaje = e.getReason() != null ? e.getReason() : status.getReasonPhrase();
		return respuesta(status, status.getReasonPhrase(), mensaje, List.of());
	}

	private ResponseEntity<ApiErrorDTO> respuesta(HttpStatus status, String error, String mensaje,
			List<String> detalles) {
		return ResponseEntity.status(status).body(ApiErrorDTO.de(status.value(), error, mensaje, detalles));
	}
}
