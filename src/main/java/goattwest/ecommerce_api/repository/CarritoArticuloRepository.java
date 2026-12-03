package goattwest.ecommerce_api.repository;

import goattwest.ecommerce_api.entity.CarritoArticulo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Acceso a datos del carrito. Recupera los artículos con su producto y permite vaciar el carrito de un usuario.
 *
 * @author Gustavo López
 */
public interface CarritoArticuloRepository extends JpaRepository<CarritoArticulo, goattwest.ecommerce_api.entity.CarritoArticuloId> {

    /**
     * Recupera el carrito de un usuario con su producto ya cargado (join fetch)
     * para evitar consultas N+1 al calcular subtotales.
     */
    @Query("""
            select c
              from CarritoArticulo c
              join fetch c.producto
             where c.usuario.id = :usuarioId
             order by c.producto.id asc
            """)
    List<CarritoArticulo> buscarPorUsuarioId(@Param("usuarioId") Long usuarioId);

    /**
     * Elimina todas las líneas del carrito de un usuario en una sola sentencia.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from CarritoArticulo c where c.usuario.id = :usuarioId")
    int vaciar(@Param("usuarioId") Long usuarioId);
}
