package ar.com.logisticasoft.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "envioEvento")
public class EnvioEvento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHora;

    @ManyToOne
    @JoinColumn(name = "id_envio")
    private Envio envio;	

    @ManyToOne
    @JoinColumn(name = "id_estado_envio")
    private EstadoEnvio estado;

    private String observacion;
}
