package goattwest.ecommerce_api.dto.auth;

import goattwest.ecommerce_api.entity.Rol;

import java.time.OffsetDateTime;

/**
 * Datos públicos de un cliente que se devuelven tras el registro. Nunca incluye la contraseña ni su hash.
 *
 * @author Gustavo López
 */
public record ClienteResponse(
        Long id,
        String nombre,
        String email,
        Rol rol,
        OffsetDateTime creadoEn
) {
}
