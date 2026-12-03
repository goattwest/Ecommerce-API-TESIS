package goattwest.ecommerce_api.util;

import goattwest.ecommerce_api.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Utilidades de paginación por cursor: valida el límite, codifica y decodifica cursores basados en el id.
 *
 * @author Gustavo López
 */
public final class PaginacionUtil {

    public static final int LIMITE_POR_DEFECTO = 20;
    public static final int LIMITE_MAXIMO = 100;

    private static final String PREFIJO_CURSOR = "id:";

    private PaginacionUtil() {
    }

    /**
     * Aplica el límite por defecto y valida que esté dentro del rango permitido.
     */
    public static int resolverLimite(Integer limite) {
        if (limite == null) {
            return LIMITE_POR_DEFECTO;
        }
        if (limite < 1 || limite > LIMITE_MAXIMO) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "PARAMETRO_INVALIDO",
                    "El parámetro limite debe estar entre 1 y " + LIMITE_MAXIMO
            );
        }
        return limite;
    }

    /**
     * Codifica el id en Base64 URL-safe para que el cliente lo trate como un
     * cursor opaco.
     */
    public static String codificarCursor(Long id) {
        String valor = PREFIJO_CURSOR + id;
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(valor.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Decodifica y valida el cursor. Un valor corrupto produce un error 400.
     */
    public static Long decodificarCursor(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return null;
        }
        try {
            String valor = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
            if (!valor.startsWith(PREFIJO_CURSOR)) {
                throw new IllegalArgumentException("Prefijo de cursor inválido");
            }
            return Long.parseLong(valor.substring(PREFIJO_CURSOR.length()));
        } catch (IllegalArgumentException ex) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "PARAMETRO_INVALIDO",
                    "El cursor proporcionado no es válido"
            );
        }
    }
}
