// src/main/java/ar/com/logisticasoft/config/DevDataSeeder.java
package ar.com.logisticasoft.config;

import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import ar.com.logisticasoft.entity.Role;
import ar.com.logisticasoft.entity.Transportista;
import ar.com.logisticasoft.entity.UserAccount;
import ar.com.logisticasoft.repository.TransportistaRepository;
import ar.com.logisticasoft.repository.UserAccountRepository;

@Configuration
public class DevDataSeeder {

  @Bean
  CommandLineRunner seed(UserAccountRepository users, TransportistaRepository transportistas,
                         PasswordEncoder encoder) {
    return args -> {
      // Asumo que ya existen transportistas con id 1 y 2 (los de tu captura):
      Transportista t1 = transportistas.findById(1L).orElseThrow();
      Transportista t2 = transportistas.findById(2L).orElseThrow();
      Transportista t3 = transportistas.findById(3L).orElseThrow();

      if (users.findByUsername("admin").isEmpty()) {
        UserAccount u = new UserAccount();
        u.setUsername("admin");
        u.setEmail("admin@demo.com");
        u.setPasswordHash(encoder.encode("admin")); // <-- password
        u.setTransportista(t1);                        // vinculado a TID=1
        u.setRoles(Set.of(Role.ADMIN));
        u.setEnabled(true);
        users.save(u);
      }
      
      if (users.findByUsername("mondez").isEmpty()) {
          UserAccount u = new UserAccount();
          u.setUsername("mondez");
          u.setEmail("mondez@demo.com");
          u.setPasswordHash(encoder.encode("mondez")); // <-- password
          u.setTransportista(t2);                        // vinculado a TID=1
          u.setRoles(Set.of(Role.TRANSPORTISTA));
          u.setEnabled(true);
          users.save(u);
        }
      
      if (users.findByUsername("correo").isEmpty()) {
          UserAccount u = new UserAccount();
          u.setUsername("correo");
          u.setEmail("correoarg@demo.com");
          u.setPasswordHash(encoder.encode("correo")); // <-- password
          u.setTransportista(t3);                        // vinculado a TID=1
          u.setRoles(Set.of(Role.TRANSPORTISTA));
          u.setEnabled(true);
          users.save(u);
        }
    };
  }
}
