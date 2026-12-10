package com.unla.epicentrogourmet.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.unla.epicentrogourmet.entities.Festival;

@Repository("festivalRepository")
public interface IFestivalRepository extends JpaRepository<Festival, Long> {

	List<Festival> findAllByOrderByFechaInicioAsc();

	
	@Query("""
			SELECT f FROM Festival f
			WHERE (:nombre IS NULL OR LOWER(f.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
			AND (:temporada IS NULL OR LOWER(f.temporada) = LOWER(:temporada))
			AND (:desde IS NULL OR f.fechaFin >= :desde)
			AND (:hasta IS NULL OR f.fechaInicio <= :hasta)
			ORDER BY f.fechaInicio ASC
			""")
	List<Festival> buscar(@Param("nombre") String nombre, @Param("temporada") String temporada,
			@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}
