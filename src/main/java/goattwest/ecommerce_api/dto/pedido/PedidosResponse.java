package goattwest.ecommerce_api.dto.pedido;

import java.util.List;

/**
 * Listado paginado de pedidos junto con el cursor para solicitar la siguiente página.
 *
 * @author Gustavo López
 */
public record PedidosResponse(
        List<PedidoResumenResponse> pedidos,
        String siguienteCursor
) {
}
