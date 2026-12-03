package goattwest.ecommerce_api.repository;

import goattwest.ecommerce_api.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Acceso a datos de usuarios. Permite buscar y comprobar la existencia de un correo electrónico.
 *
 * @author Gustavo López
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca un usuario por su correo ya normalizado.
     */
    Optional<Usuario> findByEmail(String email);

    /**
     * Comprueba si un correo ya está registrado.
     */
    boolean existsByEmail(String email);
}
