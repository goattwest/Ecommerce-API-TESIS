package goattwest.ecommerce_api.repository;

import goattwest.ecommerce_api.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * Acceso a datos de productos. Incluye la actualización atómica de stock usada al confirmar pedidos.
 *
 * @author Gustavo López
 */
public interface ProductoRepository extends JpaRepository<Producto, Long>, JpaSpecificationExecutor<Producto> {

    /**
     * Busca un producto solo si sigue activo (no fue eliminado lógicamente).
     */
    Optional<Producto> findByIdAndActivoTrue(Long id);

    /**
     * Descuenta stock de forma atómica. El WHERE exige stock suficiente y
     * producto activo, por lo que devuelve 0 si la operación ya no es válida.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Producto p
               set p.stock = p.stock - :cantidad,
                   p.actualizadoEn = :ahora
             where p.id = :productoId
               and p.activo = true
               and p.stock >= :cantidad
            """)
    int descontarStock(
            @Param("productoId") Long productoId,
            @Param("cantidad") Integer cantidad,
            @Param("ahora") OffsetDateTime ahora
    );
}
