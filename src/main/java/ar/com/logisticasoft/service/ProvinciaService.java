package ar.com.logisticasoft.service;

import java.util.List;

import ar.com.logisticasoft.dto.ProvinciaDTO;

public interface ProvinciaService {
	List<ProvinciaDTO> listar(Long paisId); // opcionalmente filtrar por país
}
