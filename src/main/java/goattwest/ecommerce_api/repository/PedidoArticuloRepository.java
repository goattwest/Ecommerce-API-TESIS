package goattwest.ecommerce_api.repository;

import goattwest.ecommerce_api.entity.PedidoArticulo;
import goattwest.ecommerce_api.entity.PedidoArticuloId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

/**
 * Acceso a datos de las líneas de pedido. Incluye una consulta agregada para contar artículos por pedido.
 *
 * @author Gustavo López
 */
public interface PedidoArticuloRepository extends JpaRepository<PedidoArticulo, PedidoArticuloId> {

    /**
     * Cuenta las líneas de cada pedido en una sola consulta agrupada.
     */
    @Query("""
            select a.pedido.id as pedidoId, count(a) as cantidad
              from PedidoArticulo a
             where a.pedido.id in :pedidoIds
             group by a.pedido.id
            """)
    List<ConteoArticulos> contarPorPedidoIds(@Param("pedidoIds") Collection<Long> pedidoIds);

    /**
     * Proyección usada por la consulta agregada de conteo.
     */
    interface ConteoArticulos {
        Long getPedidoId();

        Long getCantidad();
    }
}
