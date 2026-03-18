package ar.com.logisticasoft.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import ar.com.logisticasoft.dto.EnvioTrackingDTO;
import ar.com.logisticasoft.entity.Envio;
import ar.com.logisticasoft.entity.EnvioEvento;

@Mapper(componentModel = "spring")
public interface EnvioTrackingMapper {

    // Mapeo principal de Envio → EnvioTrackingDTO
    @Mapping(source = "nroSeguimiento", target = "nroSeguimiento")
    @Mapping(source = "estadoActual.nombre", target = "estadoActual")
    @Mapping(source = "transportista.nombreEmpresa", target = "nombreEmpresa")
    @Mapping(source = "localidadOrigen.nombre", target = "localidadOrigen")
    @Mapping(source = "localidadOrigen.provincia.nombre", target = "provinciaOrigen")
    @Mapping(source = "localidadDestino.nombre", target = "localidadDestino")
    @Mapping(source = "localidadDestino.provincia.nombre", target = "provinciaDestino")
    @Mapping(source = "eventos", target = "eventos")
    EnvioTrackingDTO toDTO(Envio envio);

    // Mapeo de EnvioEvento → EventoTrackingDTO
    @Mapping(source = "fechaHora", target = "fechaHora")
    @Mapping(source = "estado.nombre", target = "estado")
    @Mapping(source = "observacion", target = "observacion")
    EnvioTrackingDTO.EventoTrackingDTO toEventoDTO(EnvioEvento evento);
}
