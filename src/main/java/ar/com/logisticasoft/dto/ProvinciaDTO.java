package ar.com.logisticasoft.dto;

import lombok.Data;

@Data
public class ProvinciaDTO {
	  private Long id;
	  private String nombre;
	  private Long paisId;   // solo id para enviar/recibir
	  private String pais;   // nombre (solo lectura)
}
