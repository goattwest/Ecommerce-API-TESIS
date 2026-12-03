package goattwest.ecommerce_api.controller;

import goattwest.ecommerce_api.dto.carrito.ActualizarArticuloRequest;
import goattwest.ecommerce_api.dto.carrito.AgregarArticuloRequest;
import goattwest.ecommerce_api.dto.carrito.ArticuloWrapper;
import goattwest.ecommerce_api.dto.carrito.CarritoResponse;
import goattwest.ecommerce_api.security.UsuarioAutenticado;
import goattwest.ecommerce_api.service.CarritoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints del carrito del usuario autenticado. Permite consultar el carrito, agregar o actualizar artículos, eliminar uno y vaciar todo el carrito.
 *
 * @author Gustavo López
 */
@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    /**
     * Devuelve el carrito completo del usuario dueño del token.
     */
    @GetMapping
    public ResponseEntity<CarritoResponse> obtener(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(carritoService.obtener(UsuarioAutenticado.id(jwt)));
    }

    /**
     * Agrega un producto al carrito. Si el producto ya existía, acumula la
     * cantidad; responde 201 cuando se crea la línea y 200 cuando se actualiza.
     */
    @PostMapping(value = "/articulos", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ArticuloWrapper> agregar(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AgregarArticuloRequest solicitud
    ) {
        CarritoService.ResultadoAgregar resultado = carritoService.agregar(
                UsuarioAutenticado.id(jwt),
                solicitud.articulo().productoId(),
                solicitud.articulo().cantidad()
        );
        HttpStatus estado = resultado.creado() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(estado).body(new ArticuloWrapper(resultado.articulo()));
    }

    /**
     * Reemplaza la cantidad de un artículo que ya está en el carrito.
     */
    @PutMapping(value = "/articulos/{productoId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ArticuloWrapper> actualizar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long productoId,
            @Valid @RequestBody ActualizarArticuloRequest solicitud
    ) {
        return ResponseEntity.ok(new ArticuloWrapper(carritoService.actualizar(
                UsuarioAutenticado.id(jwt),
                productoId,
                solicitud.articulo().cantidad()
        )));
    }

    /**
     * Elimina un producto concreto del carrito del usuario.
     */
    @DeleteMapping("/articulos/{productoId}")
    public ResponseEntity<Void> eliminarArticulo(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long productoId
    ) {
        carritoService.eliminarArticulo(UsuarioAutenticado.id(jwt), productoId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Vacía por completo el carrito del usuario.
     */
    @DeleteMapping
    public ResponseEntity<Void> vaciar(@AuthenticationPrincipal Jwt jwt) {
        carritoService.vaciar(UsuarioAutenticado.id(jwt));
        return ResponseEntity.noContent().build();
    }
}
