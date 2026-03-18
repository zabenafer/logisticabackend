package ar.com.logisticasoft.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class EnvioDTO {
    private Long id;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String nroSeguimiento;
    private Long estadoId;
    private String estadoActual;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private LocalTime horaEntregaDesde;
    private LocalTime horaEntregaHasta;
    
    private Long cantidad;
    private Long precio;
    
    private Long clienteId;
    private String clienteNombre;
    private Long transportistaId;
    private String nombreEmpresa;
    
    private Long localidadOrigenId;
    private String direccionOrigen;
    private String localidadOrigen;
    private String provinciaOrigen;
    private String paisOrigen;

    private Long localidadDestinoId;
    private String direccionDestino;
    private String localidadDestino;
    private String provinciaDestino;
    private String paisDestino;
    private List<EnvioEventoDTO> eventos;
}
