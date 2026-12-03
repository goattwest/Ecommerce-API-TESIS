package goattwest.ecommerce_api.dto.pedido;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;

/**
 * Línea de un pedido: producto, cantidad y precio unitario congelado al momento de la compra.
 *
 * @author Gustavo López
 */
public record PedidoArticuloResponse(
        Long productoId,
        String nombre,
        Integer cantidad,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal precio
) {
}
