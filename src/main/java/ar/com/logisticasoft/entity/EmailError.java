package ar.com.logisticasoft.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "email_error")
public class EmailError {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String destinatario;
    private String asunto;
    private String mensajeError;

    private LocalDateTime fecha = LocalDateTime.now();
}
