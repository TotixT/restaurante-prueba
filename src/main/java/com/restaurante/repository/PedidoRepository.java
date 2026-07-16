package com.restaurante.repository;

import com.restaurante.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByEstado(Pedido.Estado estado);

    // Trae todos los pedidos con todos sus detalles (optimizado)
    @Query("SELECT DISTINCT p FROM Pedido p " +
           "LEFT JOIN FETCH p.detalles d " +
           "LEFT JOIN FETCH d.producto " +
           "LEFT JOIN FETCH p.cliente " +
           "ORDER BY p.id DESC")
    List<Pedido> findAllWithDetalles();

    // Trae el pedido con todos sus detalles y productos en una sola consulta
    @Query("SELECT p FROM Pedido p " +
           "LEFT JOIN FETCH p.detalles d " +
           "LEFT JOIN FETCH d.producto " +
           "LEFT JOIN FETCH p.cliente " +
           "WHERE p.id = :id")
    Optional<Pedido> findByIdWithDetalles(Long id);
}
