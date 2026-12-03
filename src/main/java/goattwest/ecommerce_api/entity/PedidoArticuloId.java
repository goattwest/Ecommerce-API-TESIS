package goattwest.ecommerce_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * Clave primaria compuesta de una línea de pedido: pedido_id y producto_id.
 *
 * @author Gustavo López
 */
@Embeddable
public class PedidoArticuloId implements Serializable {

    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    protected PedidoArticuloId() {
    }

    public PedidoArticuloId(Long pedidoId, Long productoId) {
        this.pedidoId = pedidoId;
        this.productoId = productoId;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public Long getProductoId() {
        return productoId;
    }

    /**
     * Compara ambos componentes de la clave compuesta.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PedidoArticuloId that)) {
            return false;
        }
        return Objects.equals(pedidoId, that.pedidoId) && Objects.equals(productoId, that.productoId);
    }

    /**
     * Genera un hash coherente con equals para usar la clave en colecciones.
     */
    @Override
    public int hashCode() {
        return Objects.hash(pedidoId, productoId);
    }
}
