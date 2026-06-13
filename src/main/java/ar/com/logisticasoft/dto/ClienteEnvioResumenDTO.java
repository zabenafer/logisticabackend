package ar.com.logisticasoft.dto;


import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class ClienteEnvioResumenDTO {
    private Long id;
    private String nroSeguimiento;

    private String estadoActual;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    private LocalTime horaEntregaDesde;
    private LocalTime horaEntregaHasta;

    private String nombreEmpresa;

    private String direccionOrigen;
    private String localidadOrigen;
    private String provinciaOrigen;

    private String direccionDestino;
    private String localidadDestino;
    private String provinciaDestino;
}
