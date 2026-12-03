package goattwest.ecommerce_api.dto.pedido;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Detalle completo de un pedido, incluidos su estado, total, fecha y artículos.
 *
 * @author Gustavo López
 */
public record PedidoResponse(
        Long id,
        String estado,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal total,
        OffsetDateTime creadoEn,
        List<PedidoArticuloResponse> articulos
) {
}
