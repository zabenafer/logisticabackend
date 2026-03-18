package ar.com.logisticasoft.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import lombok.Data;

@Data
public class EnvioTrackingDTO {
    private String nroSeguimiento;
    private String estadoActual;
    private String nombreEmpresa;
    private LocalTime horaEntregaDesde;
    private LocalTime horaEntregaHasta;
    private String direccionOrigen;
    private String localidadOrigen;
    private String provinciaOrigen;
    private String direccionDestino;
    private String localidadDestino;
    private String provinciaDestino;
    
    private List<EventoTrackingDTO> eventos;

    @Data
    public static class EventoTrackingDTO {
        private LocalDateTime fechaHora;
        private String estado;
        private String observacion; // opcional, podés sacarlo si no querés mostrarlo al cliente
    }
}
