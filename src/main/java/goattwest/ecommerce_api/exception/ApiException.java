package goattwest.ecommerce_api.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción de negocio controlada. Transporta el estado HTTP, el código de error y el mensaje que se devuelven al cliente.
 *
 * @author Gustavo López
 */
public class ApiException extends RuntimeException {

    private final HttpStatus estado;
    private final String codigo;

    /**
     * @param estado  código HTTP que se devolverá al cliente
     * @param codigo  código de error estable de la API
     * @param mensaje mensaje legible para el usuario
     */
    public ApiException(HttpStatus estado, String codigo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
    }

    public HttpStatus getEstado() {
        return estado;
    }

    public String getCodigo() {
        return codigo;
    }
}
