package com.unla.epicentrogourmet.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.unla.epicentrogourmet.dtos.FestivalAltaDTO;
import com.unla.epicentrogourmet.entities.Festival;

public interface IFestivalService {

	List<Festival> getAll();

	Optional<Festival> findById(Long id);

	Festival crear(FestivalAltaDTO dto);

	/*Todos los filtros son opcionales a fin de que solo se implemente un get y no uno por cada dato a consultar */
	List<Festival> buscar(String nombre, String temporada, LocalDate desde, LocalDate hasta);
}
