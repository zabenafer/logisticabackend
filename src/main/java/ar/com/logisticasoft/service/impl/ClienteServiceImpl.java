package ar.com.logisticasoft.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.com.logisticasoft.dto.ClienteDTO;
import ar.com.logisticasoft.entity.Cliente;
import ar.com.logisticasoft.entity.Localidad;
import ar.com.logisticasoft.exception.NotFoundException;
import ar.com.logisticasoft.mapper.ClienteMapper;
import ar.com.logisticasoft.repository.ClienteRepository;
import ar.com.logisticasoft.repository.LocalidadRepository;
import ar.com.logisticasoft.repository.TransportistaRepository;
import ar.com.logisticasoft.security.TenantContext;
import ar.com.logisticasoft.service.ClienteService;

@Service
public class ClienteServiceImpl implements ClienteService {
	
	private final ClienteRepository clienteRepository;
	private final TransportistaRepository transportistaRepository;
	private final ClienteMapper clienteMapper;
	private final LocalidadRepository localidadRepository;
	private final TenantContext tenant;
	
    public ClienteServiceImpl(ClienteRepository clienteRepository, TransportistaRepository transportistaRepository, ClienteMapper clienteMapper, LocalidadRepository localidadRepository, TenantContext tenant) {
        this.clienteRepository = clienteRepository;
        this.transportistaRepository = transportistaRepository;
        this.clienteMapper = clienteMapper;
        this.localidadRepository = localidadRepository;
        this.tenant = tenant;
    }

	@Override
	@Transactional(readOnly = true)
	public List<ClienteDTO> listarTodos() {
		Long tid = tenant.currentTransportistaId();
		return clienteRepository.findByTransportistaId(tid).stream().map(clienteMapper::toDTO).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ClienteDTO buscarPorId(Long id) {
		Long tid = tenant.currentTransportistaId();
		return clienteRepository.findByIdAndTransportista_Id(id, tid)
				.map(clienteMapper::toDTO)
				.orElse(null);
	}

	@Override
	@Transactional
	public ClienteDTO guardar(ClienteDTO dto) {
		Long tid = tenant.currentTransportistaId();
		Cliente cliente = clienteMapper.toEntity(dto);
		cliente.setTransportista(transportistaRepository.getReferenceById(tid));
        if (dto.getLocalidadId() != null) {
            Localidad localidad = localidadRepository.findById(dto.getLocalidadId())
                    .orElseThrow(() -> new NotFoundException("Localidad no encontrada con id " + dto.getLocalidadId()));
            cliente.setLocalidad(localidad);
        }

        Cliente guardado = clienteRepository.save(cliente);
        return clienteMapper.toDTO(guardado);
	}

	@Override
	@Transactional
	public ClienteDTO modificar(Long id, ClienteDTO dto) {
		Long tid = tenant.currentTransportistaId();
        Cliente existente = clienteRepository.findByIdAndTransportista_Id(id, tid)
                .orElseThrow(() -> new NotFoundException("Cliente no encontrado con id " + id));

        if (dto.getNombre() != null) existente.setNombre(dto.getNombre());
        if (dto.getApellido() != null) existente.setApellido(dto.getApellido());
        if (dto.getEmail() != null) existente.setEmail(dto.getEmail());
        if (dto.getTelefono() != null) existente.setTelefono(dto.getTelefono());
        if (dto.getDireccion() != null) existente.setDireccion(dto.getDireccion());

        if (dto.getLocalidadId() != null) {
            Localidad localidad = localidadRepository.findById(dto.getLocalidadId())
                    .orElseThrow(() -> new NotFoundException("Localidad no encontrada con id " + dto.getLocalidadId()));
            existente.setLocalidad(localidad);
        }

        Cliente actualizado = clienteRepository.save(existente);
        return clienteMapper.toDTO(actualizado);
	}

	@Override
	@Transactional
	public boolean eliminar(Long id) {
		Long tid = tenant.currentTransportistaId();
		if (!clienteRepository.existsByIdAndTransportista_Id(id, tid)) return false;
			clienteRepository.deleteByIdAndTransportista_Id(id, tid);
			return true;
	}

	@Override	
	@Transactional(readOnly = true)
	public List<ClienteDTO> listarPorTransportista() {
		Long tid = tenant.currentTransportistaId();
		List<Cliente> clientes = clienteRepository.findByTransportistaId(tid);
        return clientes.stream()
                .map(clienteMapper::toDTO)
                .collect(Collectors.toList());
	}
	
	 @Override
	 public Page<ClienteDTO> buscar(String q, int page, int size) {
	   Long tid = tenant.currentTransportistaId();
	   String term = (q == null) ? "" : q.trim();
	   Pageable pageable = PageRequest.of(page, size, Sort.by("nombre").ascending());
	   Page<Cliente> res = (tid == null)
	       ? clienteRepository.findByNombreContainingIgnoreCase(term, pageable)
	       : clienteRepository.findByTransportista_IdAndNombreContainingIgnoreCase(tid, term, pageable);
	   return res.map(clienteMapper::toDTO);
	 }
}
