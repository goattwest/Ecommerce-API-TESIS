package goattwest.ecommerce_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación. Arranca Spring Boot, carga la configuración y levanta el servidor embebido con todos los beans de la API.
 *
 * @author Gustavo López
 */
@SpringBootApplication
public class EcommerceApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcommerceApiApplication.class, args);
	}

}
