package ar.com.logisticasoft.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class EnvioEventoDTO {
    private Long id;
    private LocalDateTime fechaHora;
    private Long estadoId;
    private String estado;        // nombre del estado (ej: "En camino")
    private String observacion;
}
