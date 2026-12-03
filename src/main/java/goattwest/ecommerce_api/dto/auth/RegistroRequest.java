package goattwest.ecommerce_api.dto.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Solicitud de registro de un nuevo cliente. Incluye las validaciones de nombre, correo y contraseña.
 *
 * @author Gustavo López
 */
public record RegistroRequest(
        @NotNull(message = "no puede estar vacío")
        @Valid
        ClienteDatos cliente
) {

    public record ClienteDatos(
            @NotBlank(message = "no puede estar vacío")
            @Size(min = 2, max = 100, message = "debe tener entre 2 y 100 caracteres")
            String nombre,

            @NotBlank(message = "no puede estar vacío")
            @Email(message = "debe tener un formato válido")
            @Size(max = 150, message = "no debe superar los 150 caracteres")
            String email,

            @NotBlank(message = "no puede estar vacío")
            @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres")
            String password
    ) {
    }
}
