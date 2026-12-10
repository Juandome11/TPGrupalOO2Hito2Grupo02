package com.unla.epicentrogourmet.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.unla.epicentrogourmet.entities.Pedido;

@Repository("pedidoRepository")
public interface IPedidoRepository extends JpaRepository<Pedido, Long> {

    @Query("SELECT SUM(d.cantidad * pl.precioVenta) FROM DetallePedido d JOIN d.plato pl JOIN d.pedido pe "
            + "WHERE pe.unidadVenta.id = :unidadId AND pe.festival.id = :festivalId")
    BigDecimal sumarRecaudacion(@Param("unidadId") Long unidadId, @Param("festivalId") Long festivalId);

    @Query("SELECT p FROM Pedido p "
            + "WHERE (:fecha IS NULL OR p.fecha = :fecha) "
            + "AND (:festivalId IS NULL OR p.festival.id = :festivalId) "
            + "AND (:unidadId IS NULL OR p.unidadVenta.id = :unidadId)")
    List<Pedido> buscarConFiltros(
            @Param("fecha") LocalDate fecha,
            @Param("festivalId") Long festivalId,
            @Param("unidadId") Long unidadId);
}