package ar.com.logisticasoft.mapper;

import org.mapstruct.Mapper;

import ar.com.logisticasoft.dto.EstadoEnvioDTO;
import ar.com.logisticasoft.entity.EstadoEnvio;

@Mapper(componentModel = "spring")
public interface EstadoEnvioMapper {
	
	EstadoEnvioDTO toDTO(EstadoEnvio estadoEnvio);
	
	EstadoEnvio toEntity(EstadoEnvioDTO dto);
}
