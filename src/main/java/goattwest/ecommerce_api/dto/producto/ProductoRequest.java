package goattwest.ecommerce_api.dto.producto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Solicitud para crear o reemplazar un producto. Agrupa los datos y sus reglas de validación.
 *
 * @author Gustavo López
 */
public record ProductoRequest(
        @NotNull(message = "no puede estar vacío")
        @Valid
        ProductoDatos producto
) {

    public record ProductoDatos(
            @NotBlank(message = "no puede estar vacío")
            @Size(max = 150, message = "no debe superar los 150 caracteres")
            String nombre,

            @Size(max = 1000, message = "no debe superar los 1000 caracteres")
            String descripcion,

            @NotNull(message = "no puede estar vacío")
            @DecimalMin(value = "0.01", message = "debe ser mayor que 0")
            @DecimalMax(value = "9999999.99", message = "no debe superar 9999999.99")
            @Digits(integer = 7, fraction = 2, message = "debe tener como máximo 7 enteros y 2 decimales")
            BigDecimal precio,

            @NotBlank(message = "no puede estar vacío")
            @Size(max = 60, message = "no debe superar los 60 caracteres")
            String categoria,

            @NotNull(message = "no puede estar vacío")
            @Min(value = 0, message = "debe ser mayor o igual a 0")
            Integer stock
    ) {
    }
}
