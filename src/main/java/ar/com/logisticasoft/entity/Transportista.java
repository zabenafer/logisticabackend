package ar.com.logisticasoft.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "transportista")
public class Transportista {
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String apellido;
    private String nombreEmpresa;
    private String email;
    private String telefono;
    private String direccion;

    @ManyToOne
    @JoinColumn(name = "id_localidad")
    private Localidad localidad;
    
    // Prefijo para nro de seguimiento (ej: MNZ, EJE, etc.)
    @Column(name = "prefijo_seguimiento", length = 10, nullable = false)
    private String prefijoSeguimiento;
    
    // Configuración SMTP individual
    private String smtpHost;
    private Integer smtpPort;
    private String smtpUsername;
    private String smtpPassword;

}
