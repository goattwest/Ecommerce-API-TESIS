package goattwest.ecommerce_api.dto.auth;

/**
 * Respuesta exitosa del login: token JWT, tipo de autorización, duración y rol del usuario.
 *
 * @author Gustavo López
 */
public record LoginResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        String rol
) {
}
