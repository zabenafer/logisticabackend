package ar.com.logisticasoft;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import java.util.TimeZone;

import jakarta.annotation.PostConstruct;

@SpringBootApplication(exclude = { SecurityAutoConfiguration.class }) // Excluye la autoconfiguración de seguridad
public class LogisticabackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(LogisticabackendApplication.class, args);
	}
	
    @PostConstruct
    public void init() {
        // Forzar zona horaria a Argentina
        TimeZone.setDefault(TimeZone.getTimeZone("America/Argentina/Buenos_Aires"));
    }

}
