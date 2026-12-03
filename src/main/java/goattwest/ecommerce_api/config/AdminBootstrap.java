package goattwest.ecommerce_api.config;

import goattwest.ecommerce_api.entity.Rol;
import goattwest.ecommerce_api.entity.Usuario;
import goattwest.ecommerce_api.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

/**
 * Crea de forma opcional el primer usuario administrador al arrancar la aplicación. Solo actúa si existen las variables ADMIN_EMAIL y ADMIN_PASSWORD y el correo aún no está registrado.
 *
 * @author Gustavo López
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminBootstrap(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    /**
     * Se ejecuta una vez al arrancar. Si faltan las credenciales o el correo ya
     * existe, no hace nada; de lo contrario crea el administrador con BCrypt.
     */
    @Override
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(email) || !StringUtils.hasText(password)) {
            return;
        }

        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            return;
        }

        Usuario administrador = new Usuario(
                "Administrador",
                emailNormalizado,
                passwordEncoder.encode(password),
                Rol.ADMIN
        );
        usuarioRepository.save(administrador);
        log.info("Usuario administrador inicial creado: {}", emailNormalizado);
    }
}
