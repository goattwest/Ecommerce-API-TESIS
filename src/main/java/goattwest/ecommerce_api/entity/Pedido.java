package goattwest.ecommerce_api.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa la tabla "pedidos". Agrupa los artículos comprados, el total y la fecha de creación.
 *
 * @author Gustavo López
 */
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "CONFIRMADO";

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoArticulo> articulos = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(Usuario usuario, BigDecimal total) {
        this.usuario = usuario;
        this.total = total;
    }

    /**
     * Asigna fecha UTC y estado inicial antes del INSERT.
     */
    @PrePersist
    void prepararPersistencia() {
        if (creadoEn == null) {
            creadoEn = OffsetDateTime.now(ZoneOffset.UTC);
        }
        if (estado == null) {
            estado = "CONFIRMADO";
        }
    }

    /**
     * Añade una línea al pedido y mantiene ambas partes de la relación
     * sincronizadas para que Hibernate guarde la clave foránea correctamente.
     */
    public void agregarArticulo(PedidoArticulo articulo) {
        articulos.add(articulo);
        articulo.setPedido(this);
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }

    public List<PedidoArticulo> getArticulos() {
        return articulos;
    }
}
