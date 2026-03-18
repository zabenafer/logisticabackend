package ar.com.logisticasoft.dto;

import lombok.Data;

@Data
public class TransportistaDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String nombreEmpresa;
    private String email;
    private String telefono;
    private String direccion;
    private Long localidadId;
    private String localidad;
    private String provincia;
    private String pais;
    private String prefijoSeguimiento;
}
