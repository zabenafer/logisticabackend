package ar.com.logisticasoft.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.com.logisticasoft.dto.TransportistaDTO;
import ar.com.logisticasoft.entity.Localidad;
import ar.com.logisticasoft.entity.Transportista;
import ar.com.logisticasoft.mapper.TransportistaMapper;
import ar.com.logisticasoft.repository.LocalidadRepository;
import ar.com.logisticasoft.repository.TransportistaRepository;
import ar.com.logisticasoft.service.TransportistaService;

@Service
public class TransportistaServiceImpl implements TransportistaService{
	
	private final TransportistaRepository transportistaRepository;
	private final TransportistaMapper transportistaMapper;
	private final LocalidadRepository localidadRepository;
	
    public TransportistaServiceImpl(TransportistaRepository transportistaRepository, TransportistaMapper transportistaMapper, LocalidadRepository localidadRepository) {
        this.transportistaRepository = transportistaRepository;
        this.transportistaMapper = transportistaMapper;
        this.localidadRepository = localidadRepository;
    }

	@Override
	@Transactional(readOnly = true)
	public List<TransportistaDTO> listarTodos() {		
		return transportistaRepository.findAll()
				.stream()
				.map(transportistaMapper::toDTO)
				.collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public TransportistaDTO findById(Long id) {
		return transportistaRepository.findById(id)
				.map(transportistaMapper::toDTO)
				.orElse(null);
	}

	@Override
	@Transactional
	public TransportistaDTO guardar(TransportistaDTO dto) {
		Transportista transportista = transportistaMapper.toEntity(dto);
        if (dto.getLocalidadId() != null) {
            Localidad localidad = localidadRepository.findById(dto.getLocalidadId())
                    .orElseThrow(() -> new RuntimeException("Localidad no encontrada con id " + dto.getLocalidadId()));
            transportista.setLocalidad(localidad);
        }

        Transportista guardado = transportistaRepository.save(transportista);
        return transportistaMapper.toDTO(guardado);
	}

	@Override
	@Transactional
	public TransportistaDTO modificar(Long id, TransportistaDTO dto) {
		Transportista existente = transportistaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transportista no encontrado con id " + id));

        if (dto.getNombre() != null) existente.setNombre(dto.getNombre());
        if (dto.getApellido() != null) existente.setApellido(dto.getApellido());
        if (dto.getEmail() != null) existente.setEmail(dto.getEmail());
        if (dto.getTelefono() != null) existente.setTelefono(dto.getTelefono());
        if (dto.getDireccion() != null) existente.setDireccion(dto.getDireccion());

        if (dto.getLocalidadId() != null) {
            Localidad localidad = localidadRepository.findById(dto.getLocalidadId())
                    .orElseThrow(() -> new RuntimeException("Localidad no encontrada con id " + dto.getLocalidadId()));
            existente.setLocalidad(localidad);
        }

        Transportista actualizado = transportistaRepository.save(existente);
        return transportistaMapper.toDTO(actualizado);
	}

	@Override
	@Transactional
	public boolean eliminar(Long id) {
	    if (transportistaRepository.existsById(id)) {
	    	transportistaRepository.deleteById(id);
	        return true;
	    }
	    return false;
	}
}
