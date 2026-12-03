package goattwest.ecommerce_api.exception;

import goattwest.ecommerce_api.dto.common.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Traduce las excepciones de la aplicación al envelope de error uniforme, asignando el estado HTTP y el código adecuado a cada caso.
 *
 * @author Gustavo López
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Errores de negocio lanzados intencionalmente por los servicios.
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> manejarApi(ApiException ex) {
        return ResponseEntity.status(ex.getEstado())
                .body(new ErrorResponse(ex.getMessage(), ex.getCodigo()));
    }

    /**
     * Errores de validación del cuerpo de la petición. Agrupa los mensajes por
     * campo y responde 422 con el código VALIDACION_FALLIDA.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, List<String>> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.computeIfAbsent(error.getField(), clave -> new ArrayList<>())
                    .add(mensaje(error.getDefaultMessage()));
        }
        ex.getBindingResult().getGlobalErrors().forEach(error ->
                errores.computeIfAbsent(error.getObjectName(), clave -> new ArrayList<>())
                        .add(mensaje(error.getDefaultMessage())));
        return ResponseEntity.unprocessableEntity()
                .body(new ErrorResponse(errores, "VALIDACION_FALLIDA"));
    }

    /**
     * Errores de validación de parámetros de consulta o ruta.
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> manejarValidacionDeParametros(HandlerMethodValidationException ex) {
        Map<String, List<String>> errores = new LinkedHashMap<>();
        ex.getParameterValidationResults().forEach(resultado -> {
            String parametro = resultado.getMethodParameter().getParameterName();
            resultado.getResolvableErrors().forEach(error ->
                    errores.computeIfAbsent(parametro == null ? "parametro" : parametro, clave -> new ArrayList<>())
                            .add(mensaje(error.getDefaultMessage())));
        });
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(errores, "PARAMETRO_INVALIDO"));
    }

    /**
     * Violaciones de restricciones detectadas fuera del binding de un DTO.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> manejarConstraintViolation(ConstraintViolationException ex) {
        Map<String, List<String>> errores = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(violacion ->
                errores.computeIfAbsent(violacion.getPropertyPath().toString(), clave -> new ArrayList<>())
                        .add(mensaje(violacion.getMessage())));
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(errores, "PARAMETRO_INVALIDO"));
    }

    /**
     * Parámetros obligatorios ausentes o con un tipo no convertible.
     */
    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> manejarParametroInvalido(Exception ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("Parámetro inválido", "PARAMETRO_INVALIDO"));
    }

    /**
     * Cuerpo JSON ausente, mal formado o con valores no deserializables.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarJsonMalformado(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("El cuerpo JSON es inválido o está mal formado", "JSON_MALFORMADO"));
    }

    /**
     * Content-Type no soportado; la API solo acepta application/json en los cuerpos.
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> manejarTipoNoSoportado(HttpMediaTypeNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(new ErrorResponse("El Content-Type debe ser application/json", "TIPO_NO_SOPORTADO"));
    }

    /**
     * Método HTTP no permitido para la ruta solicitada.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> manejarMetodoNoPermitido(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new ErrorResponse("Método HTTP no permitido", "METODO_NO_PERMITIDO"));
    }

    /**
     * Ruta inexistente, incluidos recursos estáticos no disponibles.
     */
    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ErrorResponse> manejarRutaNoEncontrada(Exception ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("Ruta no encontrada", "RUTA_NO_ENCONTRADA"));
    }

    /**
     * La base de datos no está accesible. Se registra el error y se responde 503.
     */
    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ErrorResponse> manejarBaseDeDatosNoDisponible(DataAccessResourceFailureException ex) {
        log.error("Base de datos no disponible", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse("Base de datos no disponible", "BASE_DE_DATOS_NO_DISPONIBLE"));
    }

    /**
     * Restricciones de integridad (por ejemplo, claves duplicadas) que no se
     * hayan traducido antes a un error de negocio.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> manejarIntegridad(DataIntegrityViolationException ex) {
        log.warn("Violación de integridad de datos", ex);
        return ResponseEntity.unprocessableEntity()
                .body(new ErrorResponse("Los datos violan una restricción de la base de datos", "VALIDACION_FALLIDA"));
    }

    /**
     * Red de seguridad para cualquier excepción no controlada.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarErrorInterno(Exception ex) {
        log.error("Error interno no controlado", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Error interno del servidor", "ERROR_INTERNO"));
    }

    /**
     * Sustituye mensajes vacíos por un texto por defecto.
     */
    private String mensaje(String mensaje) {
        return mensaje == null || mensaje.isBlank() ? "valor inválido" : mensaje;
    }
}
