package ar.com.logisticasoft.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "estadoEnvio")
public class EstadoEnvio {	

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre; // Ej: "Pendiente", "En tránsito", "Entregado"
	
}
