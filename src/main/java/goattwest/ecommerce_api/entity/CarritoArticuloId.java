package goattwest.ecommerce_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * Clave primaria compuesta de un artículo del carrito: usuario_id y producto_id.
 *
 * @author Gustavo López
 */
@Embeddable
public class CarritoArticuloId implements Serializable {

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    protected CarritoArticuloId() {
    }

    public CarritoArticuloId(Long usuarioId, Long productoId) {
        this.usuarioId = usuarioId;
        this.productoId = productoId;
    }

    public Long getUsuarioId() {
        return usuarioId;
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
        if (!(o instanceof CarritoArticuloId that)) {
            return false;
        }
        return Objects.equals(usuarioId, that.usuarioId) && Objects.equals(productoId, that.productoId);
    }

    /**
     * Genera un hash coherente con equals para usar la clave en colecciones.
     */
    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, productoId);
    }
}
