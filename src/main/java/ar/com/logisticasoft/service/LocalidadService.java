package ar.com.logisticasoft.service;

import org.springframework.data.domain.Page;

import ar.com.logisticasoft.dto.LocalidadDTO;

public interface LocalidadService {
	  Page<LocalidadDTO> buscar(String q, Long provinciaId, int page, int size);
	  LocalidadDTO buscarPorId(Long id);
}
