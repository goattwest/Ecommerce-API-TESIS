package goattwest.ecommerce_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

/**
 * Entidad que representa un producto dentro del carrito de un usuario. La clave primaria es la combinación usuario-producto.
 *
 * @author Gustavo López
 */
@Entity
@Table(name = "carrito_articulos")
public class CarritoArticulo {

    @EmbeddedId
    private CarritoArticuloId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("usuarioId")
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("productoId")
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    protected CarritoArticulo() {
    }

    public CarritoArticulo(Usuario usuario, Producto producto, Integer cantidad) {
        this.id = new CarritoArticuloId(usuario.getId(), producto.getId());
        this.usuario = usuario;
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public CarritoArticuloId getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Producto getProducto() {
        return producto;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
