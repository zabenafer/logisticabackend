package ar.com.logisticasoft.entity;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "envio")
public class Envio {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, unique = true, name = "nro_seguimiento")
	private String nroSeguimiento;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    
    private LocalTime horaEntregaDesde;
    private LocalTime horaEntregaHasta;
    
    private Long cantidad;
    private Long precio;
    
    // Cliente que envía
    @ManyToOne
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;
    
    // Transportista asignado
    @ManyToOne
    @JoinColumn(name = "id_transportista")
    private Transportista transportista;
    
    // Estado actual del envío
    @ManyToOne
    @JoinColumn(name = "id_estado_envio")
    private EstadoEnvio estadoActual;
    
    // Origen
    @ManyToOne
    @JoinColumn(name = "id_localidad_origen")
    private Localidad localidadOrigen;

    private String direccionOrigen;

    // Destino
    @ManyToOne
    @JoinColumn(name = "id_localidad_destino")
    private Localidad localidadDestino;

    private String direccionDestino;
    
    @OneToMany(mappedBy = "envio")
    @OrderBy("fechaHora ASC")
    private List<EnvioEvento> eventos;
}
