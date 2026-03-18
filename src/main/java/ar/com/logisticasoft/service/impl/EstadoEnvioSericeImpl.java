package ar.com.logisticasoft.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.com.logisticasoft.dto.EstadoEnvioDTO;
import ar.com.logisticasoft.mapper.EstadoEnvioMapper;
import ar.com.logisticasoft.repository.EstadoEnvioRepository;
import ar.com.logisticasoft.service.EstadoEnvioService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EstadoEnvioSericeImpl implements EstadoEnvioService{
	
	private final EstadoEnvioRepository estadoEnvioRepository;
	private final EstadoEnvioMapper estadoEnvioMapper;

	@Override
	@Transactional(readOnly = true)
	public List<EstadoEnvioDTO> listarTodos() {
		return estadoEnvioRepository.findAll()
				.stream()
				.map(estadoEnvioMapper::toDTO)
				.collect(Collectors.toList());
	}

}
