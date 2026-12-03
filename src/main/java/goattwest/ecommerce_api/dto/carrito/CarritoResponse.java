package goattwest.ecommerce_api.dto.carrito;

/**
 * Envuelve el detalle del carrito bajo la clave JSON "carrito".
 *
 * @author Gustavo López
 */
public record CarritoResponse(CarritoDetalle carrito) {
}
