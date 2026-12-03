package goattwest.ecommerce_api.repository;

import goattwest.ecommerce_api.entity.Pedido;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de pedidos. Consulta pedidos del usuario con paginación por cursor y carga el detalle con sus artículos.
 *
 * @author Gustavo López
 */
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /**
     * Lista pedidos del usuario con paginación descendente por id. El cursor
     * indica el último id ya entregado; null significa primera página.
     */
    @Query("""
            select p
              from Pedido p
             where p.usuario.id = :usuarioId
               and (:cursor is null or p.id < :cursor)
             order by p.id desc
            """)
    List<Pedido> buscarPorUsuario(
            @Param("usuarioId") Long usuarioId,
            @Param("cursor") Long cursor,
            Pageable pageable
    );

    /**
     * Carga el detalle de un pedido del usuario junto con sus artículos y
     * productos en una sola consulta.
     */
    @EntityGraph(attributePaths = {"articulos", "articulos.producto"})
    @Query("""
            select distinct p
              from Pedido p
             where p.id = :pedidoId
               and p.usuario.id = :usuarioId
            """)
    Optional<Pedido> buscarDetalle(
            @Param("pedidoId") Long pedidoId,
            @Param("usuarioId") Long usuarioId
    );
}
