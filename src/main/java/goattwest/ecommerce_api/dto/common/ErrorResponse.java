package goattwest.ecommerce_api.dto.common;

/**
 * Formato uniforme de error de la API. Contiene los detalles en "errors" y un código estable en "codigo".
 *
 * @author Gustavo López
 */
public record ErrorResponse(Object errors, String codigo) {
}
