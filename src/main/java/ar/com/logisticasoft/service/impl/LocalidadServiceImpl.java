package ar.com.logisticasoft.service.impl;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import ar.com.logisticasoft.dto.LocalidadDTO;
import ar.com.logisticasoft.entity.Localidad;
import ar.com.logisticasoft.exception.NotFoundException;
import ar.com.logisticasoft.mapper.LocalidadMapper;
import ar.com.logisticasoft.repository.LocalidadRepository;
import ar.com.logisticasoft.service.LocalidadService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LocalidadServiceImpl implements LocalidadService{

	  private final LocalidadRepository repo;
	  private final LocalidadMapper mapper;

	  @Override
	  public Page<LocalidadDTO> buscar(String q, Long provinciaId, int page, int size) {
	    String term = (q == null) ? "" : q.trim();
	    Pageable pageable = PageRequest.of(page, size, Sort.by("nombre").ascending());
	    Page<Localidad> res = (provinciaId == null)
	        ? repo.findByNombreContainingIgnoreCase(term, pageable)
	        : repo.findByProvincia_IdAndNombreContainingIgnoreCase(provinciaId, term, pageable);
	    return res.map(mapper::toDto);
	  }

	  @Override
	  public LocalidadDTO buscarPorId(Long id) {
	    return repo.findById(id).map(mapper::toDto)
	        .orElseThrow(() -> new NotFoundException("Localidad no encontrada: " + id));
	  }
}
