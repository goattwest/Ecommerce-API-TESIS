package goattwest.ecommerce_api.dto.carrito;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Solicitud para cambiar la cantidad de un producto que ya está en el carrito. La cantidad debe estar entre 1 y 100.
 *
 * @author Gustavo López
 */
public record ActualizarArticuloRequest(
        @NotNull(message = "no puede estar vacío")
        @Valid
        ArticuloCantidad articulo
) {

    public record ArticuloCantidad(
            @NotNull(message = "no puede estar vacío")
            @Min(value = 1, message = "debe estar entre 1 y 100")
            @Max(value = 100, message = "debe estar entre 1 y 100")
            Integer cantidad
    ) {
    }
}
