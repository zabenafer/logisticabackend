package ar.com.logisticasoft.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import ar.com.logisticasoft.dto.ProvinciaDTO;
import ar.com.logisticasoft.mapper.ProvinciaMapper;
import ar.com.logisticasoft.repository.ProvinciaRepository;
import ar.com.logisticasoft.service.ProvinciaService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProvinciaServiceImpl implements ProvinciaService {
	
	  private final ProvinciaRepository repo;
	  private final ProvinciaMapper mapper;

	  @Override
	  public List<ProvinciaDTO> listar(Long paisId) {
	    var list = (paisId == null)
	        ? repo.findAllByOrderByNombreAsc()
	        : repo.findByPais_IdOrderByNombreAsc(paisId);
	    return list.stream().map(mapper::toDto).toList();
	  }
}
