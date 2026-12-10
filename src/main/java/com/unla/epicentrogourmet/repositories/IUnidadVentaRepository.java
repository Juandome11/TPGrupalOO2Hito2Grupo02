package com.unla.epicentrogourmet.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.unla.epicentrogourmet.entities.UnidadVenta;

@Repository("unidadVentaRepository")
public interface IUnidadVentaRepository extends JpaRepository<UnidadVenta, Long> {

	boolean existsByCodigo(String codigo);

	boolean existsByFestivalIdAndNombreComercialIgnoreCase(Long festivalId, String nombreComercial);

	List<UnidadVenta> findByFestivalId(Long festivalId);

	@Query("SELECT u FROM UnidadVenta u WHERE " +
            "(:nombre IS NULL OR LOWER(u.nombreComercial) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
            "(:codigo IS NULL OR LOWER(u.codigo) = LOWER(:codigo)) AND " +
            "(:festivalId IS NULL OR u.festival.id = :festivalId) AND " +
            "(:tipo IS NULL OR (:tipo = 'FOOD_TRUCK' AND TYPE(u) = FoodTrack) OR " +
            "(:tipo = 'DESARMABLE' AND TYPE(u) = Desarmable)) " +
            "ORDER BY u.nombreComercial")
    List<UnidadVenta> buscar(String nombre, String codigo, Long festivalId, String tipo);

	@Query("SELECT u FROM UnidadVenta u WHERE u.responsable.user.username = :username")
	Optional<UnidadVenta> findByResponsableUsername(String username);
}
