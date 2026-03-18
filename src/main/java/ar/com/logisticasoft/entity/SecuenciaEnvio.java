package ar.com.logisticasoft.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "secuencia_envio")
public class SecuenciaEnvio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportista_id", nullable = false, unique = true)
    private Transportista transportista;

    @Column(name = "ultimo_numero", nullable = false)
    private Long ultimoNumero = 0L;
    
    private String prefijo;
}
