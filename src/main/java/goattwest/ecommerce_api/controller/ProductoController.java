package goattwest.ecommerce_api.controller;

import goattwest.ecommerce_api.dto.producto.ProductoRequest;
import goattwest.ecommerce_api.dto.producto.ProductoResponse;
import goattwest.ecommerce_api.dto.producto.ProductoWrapper;
import goattwest.ecommerce_api.dto.producto.ProductosResponse;
import goattwest.ecommerce_api.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

/**
 * Endpoints del catálogo de productos. Las lecturas son públicas; crear, reemplazar y eliminar requiere rol ADMIN.
 *
 * @author Gustavo López
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    /**
     * Lista productos activos con filtros opcionales por nombre, categoría y
     * rango de precio. Usa cursor para desplazarse entre páginas.
     */
    @GetMapping
    public ResponseEntity<ProductosResponse> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String categoria,
            @RequestParam(name = "precio_min", required = false) BigDecimal precioMin,
            @RequestParam(name = "precio_max", required = false) BigDecimal precioMax,
            @RequestParam(required = false) Integer limite,
            @RequestParam(required = false) String cursor
    ) {
        return ResponseEntity.ok(productoService.listar(
                nombre,
                categoria,
                precioMin,
                precioMax,
                limite,
                cursor
        ));
    }

    /**
     * Devuelve un producto activo por su identificador.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductoWrapper> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(new ProductoWrapper(productoService.obtener(id)));
    }

    /**
     * Crea un producto. Solo accesible para usuarios con rol ADMIN.
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductoWrapper> crear(@Valid @RequestBody ProductoRequest solicitud) {
        ProductoResponse producto = productoService.crear(solicitud.producto());
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(producto.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(new ProductoWrapper(producto));
    }

    /**
     * Reemplaza por completo los datos editables de un producto existente.
     * Solo accesible para usuarios con rol ADMIN.
     */
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductoWrapper> reemplazar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest solicitud
    ) {
        return ResponseEntity.ok(new ProductoWrapper(productoService.reemplazar(id, solicitud.producto())));
    }

    /**
     * Realiza un borrado lógico del producto (lo marca como inactivo).
     * Solo accesible para usuarios con rol ADMIN.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
