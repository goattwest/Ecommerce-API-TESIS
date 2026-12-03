package goattwest.ecommerce_api.dto.auth;

/**
 * Envuelve la respuesta de un cliente bajo la clave JSON "cliente".
 *
 * @author Gustavo López
 */
public record ClienteWrapper(ClienteResponse cliente) {
}
