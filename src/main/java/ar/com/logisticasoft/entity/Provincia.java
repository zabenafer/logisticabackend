package ar.com.logisticasoft.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "provincia")
public class Provincia {
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "id_pais")
    private Pais pais;
    
}
