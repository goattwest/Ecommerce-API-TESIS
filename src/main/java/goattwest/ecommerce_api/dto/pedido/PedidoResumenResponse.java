package goattwest.ecommerce_api.dto.pedido;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Resumen de un pedido para los listados: estado, total, fecha y cantidad de artículos.
 *
 * @author Gustavo López
 */
public record PedidoResumenResponse(
        Long id,
        String estado,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal total,
        OffsetDateTime creadoEn,
        Integer cantidadArticulos
) {
}
