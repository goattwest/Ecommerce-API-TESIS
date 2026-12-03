package goattwest.ecommerce_api.dto.carrito;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Solicitud para agregar un producto al carrito. Identifica el producto y la cantidad deseada.
 *
 * @author Gustavo López
 */
public record AgregarArticuloRequest(
        @NotNull(message = "no puede estar vacío")
        @Valid
        ArticuloAgregar articulo
) {

    public record ArticuloAgregar(
            @NotNull(message = "no puede estar vacío")
            @Positive(message = "debe ser mayor que 0")
            Long productoId,

            @NotNull(message = "no puede estar vacío")
            @Min(value = 1, message = "debe estar entre 1 y 100")
            @Max(value = 100, message = "debe estar entre 1 y 100")
            Integer cantidad
    ) {
    }
}
