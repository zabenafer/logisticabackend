package ar.com.logisticasoft.dto;

import lombok.Data;

@Data
public class LocalidadDTO {	
	  private Long id;
	  private String nombre;
	  private Long provinciaId; // FK
	  private String provincia; // nombre (solo lectura)
	  private Long paisId;      // redundante pero útil para el front
	  private String pais;      // nombre (solo lectura)
}
