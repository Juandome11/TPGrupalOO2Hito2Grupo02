package com.unla.epicentrogourmet.controllers.api;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unla.epicentrogourmet.exceptions.NegocioException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

/**
 * Controlador de prueba: solo existe en los tests (ApiInfraestructuraTest) y no forma parte de la aplicación.
 * Está en el paquete controllers.api para que le alcance el manejador de errores de la API.
 */
@TestComponent
@RestController
@RequestMapping("/api/sonda")
public class SondaApiController {

	public record SondaDTO(@NotBlank(message = "El nombre es obligatorio") String nombre) {
	}

	@GetMapping
	public String listar() {
		return "ok";
	}

	@GetMapping("/negocio")
	public String negocio() {
		throw new NegocioException("Regla de negocio incumplida");
	}

	@GetMapping("/solo-admin")
	@PreAuthorize("hasRole('ADMIN')")
	public String soloAdmin() {
		return "admin";
	}

	@PostMapping
	public SondaDTO crear(@Valid @RequestBody SondaDTO dto) {
		return dto;
	}
}
