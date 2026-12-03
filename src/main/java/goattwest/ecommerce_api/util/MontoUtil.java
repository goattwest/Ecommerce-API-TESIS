package goattwest.ecommerce_api.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utilidades para normalizar y operar importes monetarios con dos decimales y redondeo HALF_UP.
 *
 * @author Gustavo López
 */
public final class MontoUtil {

    private MontoUtil() {
    }

    /**
     * Ajusta un importe a exactamente dos decimales usando HALF_UP.
     */
    public static BigDecimal normalizar(BigDecimal monto) {
        return monto == null ? null : monto.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula precio × cantidad y normaliza el resultado.
     */
    public static BigDecimal multiplicar(BigDecimal precio, Integer cantidad) {
        return normalizar(precio.multiply(BigDecimal.valueOf(cantidad)));
    }

    /**
     * Suma dos importes y normaliza el resultado.
     */
    public static BigDecimal sumar(BigDecimal acumulado, BigDecimal monto) {
        return normalizar(acumulado.add(monto));
    }

    /**
     * Devuelve cero con escala de dos decimales para iniciar acumulados.
     */
    public static BigDecimal cero() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
