package goattwest.ecommerce_api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Prueba de arranque del contexto de Spring con el perfil de pruebas (H2).
 *
 * @author Gustavo López
 */
@SpringBootTest
@ActiveProfiles("test")
class EcommerceApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
