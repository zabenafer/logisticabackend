package ar.com.logisticasoft.dto;
import lombok.Data;

@Data
public class ClienteDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String direccion;
    private Long localidadId;
    private String localidad;
    private String provincia; // nombre de la provincia
    private String pais;      // nombre del país (si querés también)
    private Long transportistaId;
}
