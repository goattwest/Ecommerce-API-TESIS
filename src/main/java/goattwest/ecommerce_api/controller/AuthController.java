package goattwest.ecommerce_api.controller;

import goattwest.ecommerce_api.dto.auth.ClienteWrapper;
import goattwest.ecommerce_api.dto.auth.LoginRequest;
import goattwest.ecommerce_api.dto.auth.LoginResponse;
import goattwest.ecommerce_api.dto.auth.RegistroRequest;
import goattwest.ecommerce_api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone los endpoints públicos de registro e inicio de sesión. El registro siempre crea usuarios con rol CLIENTE; el login devuelve el token JWT que se usa en el resto de la API.
 *
 * @author Gustavo López
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registra un nuevo cliente y devuelve sus datos públicos.
     * Responde con HTTP 201 cuando el registro es exitoso.
     */
    @PostMapping(value = "/registro", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClienteWrapper> registrar(@Valid @RequestBody RegistroRequest solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ClienteWrapper(authService.registrar(solicitud.cliente())));
    }

    /**
     * Valida las credenciales del usuario y devuelve un token JWT listo para
     * usarse en la cabecera Authorization de las rutas protegidas.
     */
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest solicitud) {
        return ResponseEntity.ok(authService.login(solicitud));
    }
}
