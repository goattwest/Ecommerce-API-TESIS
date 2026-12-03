package goattwest.ecommerce_api.dto.carrito;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;

/**
 * Representación de un artículo del carrito: producto, cantidad, precio unitario, subtotal y disponibilidad.
 *
 * @author Gustavo López
 */
public record CarritoArticuloResponse(
        Long productoId,
        String nombre,
        Integer cantidad,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal precio,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal subtotal,
        Boolean disponible
) {
}
