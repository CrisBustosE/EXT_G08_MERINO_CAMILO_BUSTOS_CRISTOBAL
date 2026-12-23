package cl.ipss.gestion_album;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Clase principal de la aplicación. @EnableJpaAuditing activa el llenado automático de
 * creado_en y modificado_en en las entidades que extienden Auditable.
 */
@EnableJpaAuditing
@SpringBootApplication
public class GestionAlbumApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestionAlbumApplication.class, args);
	}

}
