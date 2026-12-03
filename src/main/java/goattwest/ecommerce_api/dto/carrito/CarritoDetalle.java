package goattwest.ecommerce_api.dto.carrito;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contenido del carrito: lista de artículos y total calculado con dos decimales.
 *
 * @author Gustavo López
 */
public record CarritoDetalle(
        List<CarritoArticuloResponse> articulos,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal total
) {
}
