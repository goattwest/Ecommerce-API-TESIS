package goattwest.ecommerce_api.service;

import goattwest.ecommerce_api.dto.auth.ClienteResponse;
import goattwest.ecommerce_api.dto.auth.LoginRequest;
import goattwest.ecommerce_api.dto.auth.LoginResponse;
import goattwest.ecommerce_api.dto.auth.RegistroRequest;
import goattwest.ecommerce_api.entity.Rol;
import goattwest.ecommerce_api.entity.Usuario;
import goattwest.ecommerce_api.exception.ApiException;
import goattwest.ecommerce_api.repository.UsuarioRepository;
import goattwest.ecommerce_api.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Lógica de registro e inicio de sesión. Normaliza correos, evita duplicados, cifra contraseñas y genera el token JWT.
 *
 * @author Gustavo López
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Registra un cliente nuevo. El correo se normaliza a minúsculas y la
     * contraseña se guarda únicamente como hash BCrypt.
     */
    @Transactional
    public ClienteResponse registrar(RegistroRequest.ClienteDatos datos) {
        String email = normalizarEmail(datos.email());

        // Comprobación temprana para dar un error claro sin llegar a la base de datos.
        if (usuarioRepository.existsByEmail(email)) {
            throw correoDuplicado();
        }

        Usuario usuario = new Usuario(
                datos.nombre().trim(),
                email,
                passwordEncoder.encode(datos.password()),
                Rol.CLIENTE
        );

        try {
            // saveAndFlush fuerza la restricción UNIQUE y detecta duplicados concurrentes.
            usuario = usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException ex) {
            throw correoDuplicado();
        }

        return mapearCliente(usuario);
    }

    /**
     * Verifica las credenciales y genera el token JWT del usuario. Se devuelve
     * el mismo error para correo inexistente y contraseña incorrecta.
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest solicitud) {
        String email = normalizarEmail(solicitud.email());
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);

        if (usuario == null || !passwordEncoder.matches(solicitud.password(), usuario.getPasswordHash())) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "CREDENCIALES_INVALIDAS",
                    "Credenciales inválidas"
            );
        }

        String token = jwtService.generar(usuario);
        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpiracionSegundos(),
                usuario.getRol().name()
        );
    }

    /**
     * Convierte la entidad en el DTO público, sin exponer el hash de la contraseña.
     */
    private ClienteResponse mapearCliente(Usuario usuario) {
        return new ClienteResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol(),
                usuario.getCreadoEn()
        );
    }

    /**
     * Unifica el formato del correo para que la unicidad no dependa de mayúsculas.
     */
    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Error de negocio usado tanto en la comprobación previa como en la
     * restricción UNIQUE de la base de datos.
     */
    private ApiException correoDuplicado() {
        return new ApiException(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "EMAIL_DUPLICADO",
                "El correo electrónico ya está registrado"
        );
    }
}
