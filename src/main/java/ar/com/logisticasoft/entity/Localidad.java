package ar.com.logisticasoft.entity;

import jakarta.persistence.*;

import lombok.Data;

@Data
@Entity
@Table(name = "localidad")
public class Localidad {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String nombre;
	
	@ManyToOne()
	@JoinColumn(name = "id_provincia")
	private Provincia provincia;

}
