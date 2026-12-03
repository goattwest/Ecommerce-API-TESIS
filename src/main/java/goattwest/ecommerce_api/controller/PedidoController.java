package goattwest.ecommerce_api.controller;

import goattwest.ecommerce_api.dto.pedido.PedidoResponse;
import goattwest.ecommerce_api.dto.pedido.PedidoWrapper;
import goattwest.ecommerce_api.dto.pedido.PedidosResponse;
import goattwest.ecommerce_api.security.UsuarioAutenticado;
import goattwest.ecommerce_api.service.PedidoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Endpoints para crear pedidos a partir del carrito y consultar el historial o el detalle de un pedido del usuario autenticado.
 *
 * @author Gustavo López
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /**
     * Convierte el carrito actual en un pedido, descuenta stock y devuelve la
     * ubicación del recurso creado en la cabecera Location.
     */
    @PostMapping
    public ResponseEntity<PedidoWrapper> crear(@AuthenticationPrincipal Jwt jwt) {
        PedidoResponse pedido = pedidoService.crear(UsuarioAutenticado.id(jwt));
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(pedido.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(new PedidoWrapper(pedido));
    }

    /**
     * Lista los pedidos del usuario con paginación por cursor. El cursor es
     * opaco para el cliente y permite continuar desde la última página.
     */
    @GetMapping
    public ResponseEntity<PedidosResponse> listar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) Integer limite,
            @RequestParam(required = false) String cursor
    ) {
        return ResponseEntity.ok(pedidoService.listar(
                UsuarioAutenticado.id(jwt),
                limite,
                cursor
        ));
    }

    /**
     * Devuelve el detalle de un pedido solo si pertenece al usuario del token.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PedidoWrapper> obtener(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(new PedidoWrapper(
                pedidoService.obtener(UsuarioAutenticado.id(jwt), id)
        ));
    }
}
