package goattwest.ecommerce_api.security;

import goattwest.ecommerce_api.entity.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Genera los tokens JWT firmados con HS256. El sujeto del token es el id del usuario y se incluyen su rol y correo.
 *
 * @author Gustavo López
 */
@Service
public class JwtService {

    public static final String EMISOR = "ecommerce-api";

    private final JwtEncoder jwtEncoder;
    private final long expiracionSegundos;

    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${app.jwt.expiration-seconds:3600}") long expiracionSegundos
    ) {
        this.jwtEncoder = jwtEncoder;
        this.expiracionSegundos = expiracionSegundos;
    }

    /**
     * Construye y firma un JWT con el id del usuario como sujeto, su rol y su
     * correo. La expiración se toma de app.jwt.expiration-seconds.
     */
    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(expiracionSegundos))
                .subject(String.valueOf(usuario.getId()))
                .claim("rol", usuario.getRol().name())
                .claim("email", usuario.getEmail())
                .build();

        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }

    /**
     * Expone la duración configurada para incluirla en la respuesta del login.
     */
    public long getExpiracionSegundos() {
        return expiracionSegundos;
    }
}
