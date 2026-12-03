package goattwest.ecommerce_api.dto.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * Credenciales enviadas por el cliente para iniciar sesión.
 *
 * @author Gustavo López
 */
public record LoginRequest(
        @NotBlank(message = "no puede estar vacío")
        String email,

        @NotBlank(message = "no puede estar vacío")
        String password
) {
}
