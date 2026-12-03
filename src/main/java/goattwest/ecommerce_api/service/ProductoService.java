package goattwest.ecommerce_api.service;

import goattwest.ecommerce_api.dto.producto.ProductoRequest;
import goattwest.ecommerce_api.dto.producto.ProductoResponse;
import goattwest.ecommerce_api.dto.producto.ProductosResponse;
import goattwest.ecommerce_api.entity.Producto;
import goattwest.ecommerce_api.exception.ApiException;
import goattwest.ecommerce_api.repository.ProductoRepository;
import goattwest.ecommerce_api.util.MontoUtil;
import goattwest.ecommerce_api.util.PaginacionUtil;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lógica del catálogo de productos: filtros, búsqueda, paginación por cursor, creación, reemplazo y borrado lógico.
 *
 * @author Gustavo López
 */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    /**
     * Lista productos activos aplicando filtros dinámicos y paginación por
     * cursor. Se piden limite + 1 filas para saber si existe una página siguiente.
     */
    @Transactional(readOnly = true)
    public ProductosResponse listar(
            String nombre,
            String categoria,
            BigDecimal precioMin,
            BigDecimal precioMax,
            Integer limite,
            String cursor
    ) {
        int limiteResuelto = PaginacionUtil.resolverLimite(limite);
        Long cursorId = PaginacionUtil.decodificarCursor(cursor);
        validarRangoPrecios(precioMin, precioMax);

        // La Specification se construye solo con los filtros presentes en la petición.
        Specification<Producto> filtros = (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            // Los productos eliminados lógicamente nunca se devuelven.
            condiciones.add(cb.isTrue(root.get("activo")));

            if (StringUtils.hasText(nombre)) {
                condiciones.add(cb.like(
                        cb.lower(root.get("nombre")),
                        "%" + nombre.trim().toLowerCase(Locale.ROOT) + "%"
                ));
            }
            if (StringUtils.hasText(categoria)) {
                condiciones.add(cb.equal(root.get("categoria"), categoria.trim()));
            }
            if (precioMin != null) {
                condiciones.add(cb.greaterThanOrEqualTo(root.get("precio"), precioMin));
            }
            if (precioMax != null) {
                condiciones.add(cb.lessThanOrEqualTo(root.get("precio"), precioMax));
            }
            if (cursorId != null) {
                condiciones.add(cb.greaterThan(root.get("id"), cursorId));
            }

            return cb.and(condiciones.toArray(new Predicate[0]));
        };

        List<Producto> encontrados = productoRepository.findAll(
                filtros,
                PageRequest.of(0, limiteResuelto + 1, Sort.by(Sort.Direction.ASC, "id"))
        ).getContent();

        // La fila extra solo sirve para detectar que hay más resultados.
        boolean hayMas = encontrados.size() > limiteResuelto;
        if (hayMas) {
            encontrados = new ArrayList<>(encontrados.subList(0, limiteResuelto));
        }

        String siguienteCursor = hayMas && !encontrados.isEmpty()
                ? PaginacionUtil.codificarCursor(encontrados.getLast().getId())
                : null;

        List<ProductoResponse> productos = encontrados.stream()
                .map(this::mapear)
                .toList();

        return new ProductosResponse(productos, siguienteCursor);
    }

    /**
     * Busca un producto activo por id o lanza PRODUCTO_NO_ENCONTRADO.
     */
    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        Producto producto = productoRepository.findByIdAndActivoTrue(id)
                .orElseThrow(this::productoNoEncontrado);
        return mapear(producto);
    }

    /**
     * Crea un producto normalizando el precio a dos decimales.
     */
    @Transactional
    public ProductoResponse crear(ProductoRequest.ProductoDatos datos) {
        Producto producto = new Producto(
                datos.nombre().trim(),
                datos.descripcion(),
                MontoUtil.normalizar(datos.precio()),
                datos.categoria().trim(),
                datos.stock()
        );
        producto = productoRepository.saveAndFlush(producto);
        return mapear(producto);
    }

    /**
     * Reemplaza los datos editables de un producto activo existente.
     */
    @Transactional
    public ProductoResponse reemplazar(Long id, ProductoRequest.ProductoDatos datos) {
        Producto producto = productoRepository.findByIdAndActivoTrue(id)
                .orElseThrow(this::productoNoEncontrado);

        producto.setNombre(datos.nombre().trim());
        producto.setDescripcion(datos.descripcion());
        producto.setPrecio(MontoUtil.normalizar(datos.precio()));
        producto.setCategoria(datos.categoria().trim());
        producto.setStock(datos.stock());

        producto = productoRepository.saveAndFlush(producto);
        return mapear(producto);
    }

    /**
     * Aplica borrado lógico: el registro permanece en la base de datos, pero
     * deja de ser visible y no puede volver a eliminarse.
     */
    @Transactional
    public void eliminar(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(this::productoNoEncontrado);

        if (!producto.isActivo()) {
            throw productoNoEncontrado();
        }

        producto.setActivo(false);
        productoRepository.saveAndFlush(producto);
    }

    /**
     * Valida que los filtros de precio sean coherentes antes de consultar.
     */
    private void validarRangoPrecios(BigDecimal precioMin, BigDecimal precioMax) {
        if (precioMin != null && precioMin.signum() < 0) {
            throw parametroInvalido("El parámetro precio_min no puede ser negativo");
        }
        if (precioMax != null && precioMax.signum() < 0) {
            throw parametroInvalido("El parámetro precio_max no puede ser negativo");
        }
        if (precioMin != null && precioMax != null && precioMin.compareTo(precioMax) > 0) {
            throw parametroInvalido("El parámetro precio_min no puede ser mayor que precio_max");
        }
    }

    /**
     * Convierte la entidad al DTO de respuesta, normalizando el precio.
     */
    private ProductoResponse mapear(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                MontoUtil.normalizar(producto.getPrecio()),
                producto.getCategoria(),
                producto.getStock(),
                producto.isActivo(),
                producto.getCreadoEn(),
                producto.getActualizadoEn()
        );
    }

    private ApiException productoNoEncontrado() {
        return new ApiException(
                HttpStatus.NOT_FOUND,
                "PRODUCTO_NO_ENCONTRADO",
                "Producto no encontrado"
        );
    }

    private ApiException parametroInvalido(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", mensaje);
    }
}
