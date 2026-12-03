package goattwest.ecommerce_api.service;

import goattwest.ecommerce_api.dto.pedido.PedidoArticuloResponse;
import goattwest.ecommerce_api.dto.pedido.PedidoResponse;
import goattwest.ecommerce_api.dto.pedido.PedidoResumenResponse;
import goattwest.ecommerce_api.dto.pedido.PedidosResponse;
import goattwest.ecommerce_api.entity.CarritoArticulo;
import goattwest.ecommerce_api.entity.Pedido;
import goattwest.ecommerce_api.entity.PedidoArticulo;
import goattwest.ecommerce_api.entity.Producto;
import goattwest.ecommerce_api.entity.Usuario;
import goattwest.ecommerce_api.exception.ApiException;
import goattwest.ecommerce_api.repository.CarritoArticuloRepository;
import goattwest.ecommerce_api.repository.PedidoArticuloRepository;
import goattwest.ecommerce_api.repository.PedidoRepository;
import goattwest.ecommerce_api.repository.ProductoRepository;
import goattwest.ecommerce_api.repository.UsuarioRepository;
import goattwest.ecommerce_api.util.MontoUtil;
import goattwest.ecommerce_api.util.PaginacionUtil;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lógica de pedidos. Crea el pedido de forma atómica, descuenta stock, congela precios y vacía el carrito; también pagina y consulta pedidos.
 *
 * @author Gustavo López
 */
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PedidoArticuloRepository pedidoArticuloRepository;
    private final CarritoArticuloRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            PedidoArticuloRepository pedidoArticuloRepository,
            CarritoArticuloRepository carritoRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoArticuloRepository = pedidoArticuloRepository;
        this.carritoRepository = carritoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Crea un pedido a partir del carrito en una única transacción:
     * valida disponibilidad, descuenta stock de forma atómica, guarda el
     * pedido con los precios congelados y finalmente vacía el carrito.
     */
    @Transactional
    public PedidoResponse crear(Long usuarioId) {
        List<CarritoArticulo> carrito = carritoRepository.buscarPorUsuarioId(usuarioId);
        if (carrito.isEmpty()) {
            throw new ApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "CARRITO_VACIO",
                    "El carrito está vacío"
            );
        }

        // Ordenar por producto reduce el riesgo de bloqueos cruzados entre pedidos concurrentes.
        carrito.sort(Comparator.comparing(articulo -> articulo.getProducto().getId()));

        // Primera pasada: validar todo antes de modificar stock.
        List<LineaPedido> lineas = new ArrayList<>();
        for (CarritoArticulo articulo : carrito) {
            Producto producto = articulo.getProducto();
            if (!producto.isActivo()) {
                throw productoNoDisponible(producto);
            }
            if (producto.getStock() < articulo.getCantidad()) {
                throw stockInsuficiente(producto, articulo.getCantidad());
            }
            lineas.add(new LineaPedido(
                    producto.getId(),
                    producto.getNombre(),
                    articulo.getCantidad(),
                    MontoUtil.normalizar(producto.getPrecio())
            ));
        }

        // Segunda pasada: el UPDATE condicional evita sobreventa si otro pedido
        // modificó el stock entre la validación y este momento.
        OffsetDateTime ahora = OffsetDateTime.now(ZoneOffset.UTC);
        for (LineaPedido linea : lineas) {
            int filasActualizadas = productoRepository.descontarStock(
                    linea.productoId(),
                    linea.cantidad(),
                    ahora
            );
            if (filasActualizadas == 0) {
                Producto actual = productoRepository.findById(linea.productoId()).orElse(null);
                if (actual == null || !actual.isActivo()) {
                    throw productoNoDisponible(linea.productoId(), linea.nombre());
                }
                throw stockInsuficiente(actual, linea.cantidad());
            }
        }

        // El total se calcula con los precios capturados antes de descontar stock.
        BigDecimal total = MontoUtil.cero();
        for (LineaPedido linea : lineas) {
            total = MontoUtil.sumar(total, MontoUtil.multiplicar(linea.precio(), linea.cantidad()));
        }

        // getReferenceById evita una consulta adicional: solo se necesita la FK.
        Usuario usuario = usuarioRepository.getReferenceById(usuarioId);
        Pedido pedido = new Pedido(usuario, total);
        pedidoRepository.save(pedido);

        for (LineaPedido linea : lineas) {
            Producto referencia = productoRepository.getReferenceById(linea.productoId());
            PedidoArticulo articulo = new PedidoArticulo(
                    pedido,
                    referencia,
                    linea.cantidad(),
                    linea.precio()
            );
            pedido.agregarArticulo(articulo);
        }

        // Se guarda el pedido antes de vaciar el carrito para que cualquier
        // error provoque el rollback completo de la transacción.
        pedido = pedidoRepository.saveAndFlush(pedido);
        PedidoResponse respuesta = mapearDetalle(pedido);
        carritoRepository.vaciar(usuarioId);
        return respuesta;
    }

    /**
     * Lista los pedidos del usuario de más reciente a más antiguo usando el id
     * como cursor descendente. Incluye el conteo de artículos de cada pedido.
     */
    @Transactional(readOnly = true)
    public PedidosResponse listar(Long usuarioId, Integer limite, String cursor) {
        int limiteResuelto = PaginacionUtil.resolverLimite(limite);
        Long cursorId = PaginacionUtil.decodificarCursor(cursor);

        List<Pedido> encontrados = pedidoRepository.buscarPorUsuario(
                usuarioId,
                cursorId,
                PageRequest.of(0, limiteResuelto + 1)
        );

        boolean hayMas = encontrados.size() > limiteResuelto;
        if (hayMas) {
            encontrados = new ArrayList<>(encontrados.subList(0, limiteResuelto));
        }

        Map<Long, Long> conteos = contarArticulos(encontrados);

        List<PedidoResumenResponse> pedidos = encontrados.stream()
                .map(pedido -> new PedidoResumenResponse(
                        pedido.getId(),
                        pedido.getEstado(),
                        MontoUtil.normalizar(pedido.getTotal()),
                        pedido.getCreadoEn(),
                        conteos.getOrDefault(pedido.getId(), 0L).intValue()
                ))
                .toList();

        String siguienteCursor = hayMas && !encontrados.isEmpty()
                ? PaginacionUtil.codificarCursor(encontrados.getLast().getId())
                : null;

        return new PedidosResponse(pedidos, siguienteCursor);
    }

    /**
     * Obtiene el detalle de un pedido validando que pertenezca al usuario.
     */
    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long usuarioId, Long pedidoId) {
        Pedido pedido = pedidoRepository.buscarDetalle(pedidoId, usuarioId)
                .orElseThrow(this::pedidoNoEncontrado);
        return mapearDetalle(pedido);
    }

    /**
     * Cuenta los artículos de varios pedidos en una sola consulta agrupada.
     */
    private Map<Long, Long> contarArticulos(List<Pedido> pedidos) {
        if (pedidos.isEmpty()) {
            return Map.of();
        }
        List<Long> ids = pedidos.stream().map(Pedido::getId).toList();
        Map<Long, Long> conteos = new HashMap<>();
        for (PedidoArticuloRepository.ConteoArticulos conteo
                : pedidoArticuloRepository.contarPorPedidoIds(ids)) {
            conteos.put(conteo.getPedidoId(), conteo.getCantidad());
        }
        return conteos;
    }

    /**
     * Convierte el pedido y sus líneas al DTO de detalle.
     */
    private PedidoResponse mapearDetalle(Pedido pedido) {
        List<PedidoArticuloResponse> articulos = pedido.getArticulos().stream()
                .sorted(Comparator.comparing(articulo -> articulo.getProducto().getId()))
                .map(articulo -> new PedidoArticuloResponse(
                        articulo.getProducto().getId(),
                        articulo.getProducto().getNombre(),
                        articulo.getCantidad(),
                        MontoUtil.normalizar(articulo.getPrecioUnitario())
                ))
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getEstado(),
                MontoUtil.normalizar(pedido.getTotal()),
                pedido.getCreadoEn(),
                articulos
        );
    }

    private ApiException productoNoDisponible(Producto producto) {
        return productoNoDisponible(producto.getId(), producto.getNombre());
    }

    private ApiException productoNoDisponible(Long productoId, String nombre) {
        return new ApiException(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "PRODUCTO_NO_DISPONIBLE",
                "Producto no disponible: " + productoId + " (" + nombre + ")"
        );
    }

    private ApiException stockInsuficiente(Producto producto, Integer solicitado) {
        return new ApiException(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "STOCK_INSUFICIENTE",
                "Stock insuficiente para el producto " + producto.getId()
                        + " (" + producto.getNombre() + "): solicitado " + solicitado
                        + ", disponible " + producto.getStock()
        );
    }

    private ApiException pedidoNoEncontrado() {
        return new ApiException(
                HttpStatus.NOT_FOUND,
                "PEDIDO_NO_ENCONTRADO",
                "Pedido no encontrado"
        );
    }

    /**
     * Datos inmutables de una línea antes de persistir el pedido. El precio se
     * captura aquí para que el pedido conserve el valor del momento de compra.
     */
    private record LineaPedido(Long productoId, String nombre, Integer cantidad, BigDecimal precio) {
    }
}
