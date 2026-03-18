package ar.com.logisticasoft.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import ar.com.logisticasoft.dto.EnvioEventoDTO;
import ar.com.logisticasoft.entity.EnvioEvento;
import ar.com.logisticasoft.entity.EstadoEnvio;

@Mapper(componentModel = "spring")
public interface EnvioEventoMapper {

	@Mapping(source = "estado.id", target = "estadoId")
    @Mapping(source = "estado.nombre", target = "estado")
    EnvioEventoDTO toDTO(EnvioEvento evento);
	
	@Mapping(source = "estadoId", target = "estado", qualifiedByName = "mapEstadoFromIdEvento")
    EnvioEvento toEntity(EnvioEventoDTO dto);

    @Named("mapEstadoFromNombre")
    default EstadoEnvio mapEstadoFromNombre(String nombre) {
        if (nombre == null) return null;
        EstadoEnvio e = new EstadoEnvio();
        e.setNombre(nombre);
        return e;
    }
    @Named("mapEstadoFromIdEvento")
    default EstadoEnvio mapEstadoFromIdEvento(Long id) {
        if (id == null) return null;
        EstadoEnvio e = new EstadoEnvio();
        e.setId(id);
        return e;
    }
}
