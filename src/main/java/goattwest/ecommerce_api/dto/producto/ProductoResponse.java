package goattwest.ecommerce_api.dto.producto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Representación pública de un producto, con precios en formato string y fechas ISO-8601.
 *
 * @author Gustavo López
 */
public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal precio,
        String categoria,
        Integer stock,
        Boolean activo,
        OffsetDateTime creadoEn,
        OffsetDateTime actualizadoEn
) {
}
