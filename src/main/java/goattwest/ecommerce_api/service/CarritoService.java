package goattwest.ecommerce_api.service;

import goattwest.ecommerce_api.dto.carrito.CarritoArticuloResponse;
import goattwest.ecommerce_api.dto.carrito.CarritoDetalle;
import goattwest.ecommerce_api.dto.carrito.CarritoResponse;
import goattwest.ecommerce_api.entity.CarritoArticulo;
import goattwest.ecommerce_api.entity.CarritoArticuloId;
import goattwest.ecommerce_api.entity.Producto;
import goattwest.ecommerce_api.entity.Usuario;
import goattwest.ecommerce_api.exception.ApiException;
import goattwest.ecommerce_api.repository.CarritoArticuloRepository;
import goattwest.ecommerce_api.repository.ProductoRepository;
import goattwest.ecommerce_api.repository.UsuarioRepository;
import goattwest.ecommerce_api.util.MontoUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Lógica del carrito: agrega o actualiza artículos, valida productos disponibles y calcula subtotales y total.
 *
 * @author Gustavo López
 */
@Service
public class CarritoService {

    private final CarritoArticuloRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public CarritoService(
            CarritoArticuloRepository carritoRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.carritoRepository = carritoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Agrega una cantidad de producto al carrito. Si la línea ya existe se
     * acumula la cantidad y se valida el máximo de 100 unidades.
     */
    @Transactional
    public ResultadoAgregar agregar(Long usuarioId, Long productoId, Integer cantidad) {
        Usuario usuario = obtenerUsuario(usuarioId);
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> productoNoEncontrado(productoId));

        if (!producto.isActivo()) {
            throw productoNoDisponible(productoId);
        }

        CarritoArticuloId id = new CarritoArticuloId(usuarioId, productoId);
        CarritoArticulo articulo = carritoRepository.findById(id).orElse(null);

        if (articulo != null) {
            // Si el producto ya está en el carrito, se suma a la cantidad existente.
            int cantidadAcumulada = articulo.getCantidad() + cantidad;
            if (cantidadAcumulada > 100) {
                throw new ApiException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "VALIDACION_FALLIDA",
                        "La cantidad acumulada del producto no puede superar 100"
                );
            }
            articulo.setCantidad(cantidadAcumulada);
            carritoRepository.saveAndFlush(articulo);
            return new ResultadoAgregar(false, mapear(articulo));
        }

        CarritoArticulo nuevo = new CarritoArticulo(usuario, producto, cantidad);
        nuevo = carritoRepository.saveAndFlush(nuevo);
        return new ResultadoAgregar(true, mapear(nuevo));
    }

    /**
     * Reemplaza la cantidad de una línea existente del carrito.
     */
    @Transactional
    public CarritoArticuloResponse actualizar(Long usuarioId, Long productoId, Integer cantidad) {
        CarritoArticuloId id = new CarritoArticuloId(usuarioId, productoId);
        CarritoArticulo articulo = carritoRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "ARTICULO_NO_EN_CARRITO",
                        "El producto no está en el carrito"
                ));

        articulo.setCantidad(cantidad);
        articulo = carritoRepository.saveAndFlush(articulo);
        return mapear(articulo);
    }

    /**
     * Devuelve el carrito con los subtotales de cada línea y el total general.
     */
    @Transactional(readOnly = true)
    public CarritoResponse obtener(Long usuarioId) {
        List<CarritoArticulo> articulos = carritoRepository.buscarPorUsuarioId(usuarioId);
        List<CarritoArticuloResponse> respuestas = new ArrayList<>();
        BigDecimal total = MontoUtil.cero();

        for (CarritoArticulo articulo : articulos) {
            CarritoArticuloResponse respuesta = mapear(articulo);
            respuestas.add(respuesta);
            total = MontoUtil.sumar(total, respuesta.subtotal());
        }

        return new CarritoResponse(new CarritoDetalle(respuestas, total));
    }

    /**
     * Elimina todas las líneas del carrito del usuario con una sola consulta.
     */
    @Transactional
    public void vaciar(Long usuarioId) {
        carritoRepository.vaciar(usuarioId);
    }

    /**
     * Elimina un producto concreto del carrito o lanza ARTICULO_NO_EN_CARRITO.
     */
    @Transactional
    public void eliminarArticulo(Long usuarioId, Long productoId) {
        CarritoArticuloId id = new CarritoArticuloId(usuarioId, productoId);
        CarritoArticulo articulo = carritoRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "ARTICULO_NO_EN_CARRITO",
                        "El producto no está en el carrito"
                ));
        carritoRepository.delete(articulo);
        carritoRepository.flush();
    }

    /**
     * Construye la respuesta de una línea calculando precio y subtotal con dos decimales.
     */
    private CarritoArticuloResponse mapear(CarritoArticulo articulo) {
        Producto producto = articulo.getProducto();
        BigDecimal precio = MontoUtil.normalizar(producto.getPrecio());
        return new CarritoArticuloResponse(
                producto.getId(),
                producto.getNombre(),
                articulo.getCantidad(),
                precio,
                MontoUtil.multiplicar(precio, articulo.getCantidad()),
                producto.isActivo()
        );
    }

    /**
     * Recupera el usuario del token; si ya no existe, el token deja de ser válido.
     */
    private Usuario obtenerUsuario(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "TOKEN_INVALIDO",
                        "Token inválido"
                ));
    }

    private ApiException productoNoEncontrado(Long productoId) {
        return new ApiException(
                HttpStatus.NOT_FOUND,
                "PRODUCTO_NO_ENCONTRADO",
                "Producto no encontrado: " + productoId
        );
    }

    private ApiException productoNoDisponible(Long productoId) {
        return new ApiException(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "PRODUCTO_NO_DISPONIBLE",
                "Producto no disponible: " + productoId
        );
    }

    /**
     * Resultado interno de agregar: indica si la línea se creó (201) o solo se
     * actualizó (200) y devuelve el artículo resultante.
     */
    public record ResultadoAgregar(boolean creado, CarritoArticuloResponse articulo) {
    }
}
