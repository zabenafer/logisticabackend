package ar.com.logisticasoft.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "cliente")
public class Cliente {
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String direccion;

    @ManyToOne
    @JoinColumn(name = "id_localidad")
    private Localidad localidad;    
    
    @ManyToOne
    @JoinColumn(name = "id_transportista")
    private Transportista transportista;

}
