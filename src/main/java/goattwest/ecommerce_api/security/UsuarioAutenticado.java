package goattwest.ecommerce_api.security;

import goattwest.ecommerce_api.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Utilidad para extraer y validar el id del usuario autenticado desde el sujeto del JWT.
 *
 * @author Gustavo López
 */
public final class UsuarioAutenticado {

    private UsuarioAutenticado() {
    }

    /**
     * Convierte el sujeto del JWT a Long. Si no es numérico, el token se
     * considera inválido y se responde 401.
     */
    public static Long id(Jwt jwt) {
        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException | NullPointerException ex) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "TOKEN_INVALIDO",
                    "Token inválido"
            );
        }
    }
}
