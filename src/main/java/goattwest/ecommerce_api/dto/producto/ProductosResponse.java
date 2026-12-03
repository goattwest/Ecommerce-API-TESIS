package goattwest.ecommerce_api.dto.producto;

import java.util.List;

/**
 * Listado paginado de productos junto con el cursor para solicitar la siguiente página.
 *
 * @author Gustavo López
 */
public record ProductosResponse(
        List<ProductoResponse> productos,
        String siguienteCursor
) {
}
