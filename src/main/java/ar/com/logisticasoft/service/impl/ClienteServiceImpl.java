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

		List<Cliente> clientes;

		if (tenant.isAdmin()) {
			clientes = clienteRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
		} else {
			Long tid = tenant.currentTransportistaIdRequired();
			clientes = clienteRepository.findByTransportistaId(tid);
		}

		return clientes.stream()
				.map(clienteMapper::toDTO)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ClienteDTO buscarPorId(Long id) {
		if (tenant.isAdmin()) {
			return clienteRepository.findById(id)
					.map(clienteMapper::toDTO)
					.orElse(null);
		}

		Long tid = tenant.currentTransportistaIdRequired();
		return clienteRepository.findByIdAndTransportista_Id(id, tid)
				.map(clienteMapper::toDTO)
				.orElse(null);
	}

	@Override
	@Transactional
	public ClienteDTO guardar(ClienteDTO dto) {
		Long tid;

		if (tenant.isAdmin()) {
			//provisorio para probar crear con admin linea 81
			dto.setTransportistaId(2L);
			if (dto.getTransportistaId() == null) {
				throw new IllegalArgumentException("Para ADMIN, transportistaId es obligatorio al crear un cliente");
			}
			tid = dto.getTransportistaId();
		} else {
			tid = tenant.currentTransportistaIdRequired();
		}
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
		Cliente existente;

		if (tenant.isAdmin()) {
			existente = clienteRepository.findById(id)
					.orElseThrow(() -> new NotFoundException("Cliente no encontrado con id " + id));
		} else {
			Long tid = tenant.currentTransportistaIdRequired();
			existente = clienteRepository.findByIdAndTransportista_Id(id, tid)
					.orElseThrow(() -> new NotFoundException("Cliente no encontrado con id " + id));
		}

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
		if (tenant.isAdmin()) {
			if (!clienteRepository.existsById(id)) return false;
			clienteRepository.deleteById(id);
			return true;
		}

		Long tid = tenant.currentTransportistaIdRequired();
		if (!clienteRepository.existsByIdAndTransportista_Id(id, tid)) return false;

		clienteRepository.deleteByIdAndTransportista_Id(id, tid);
		return true;
	}

	@Override	
	@Transactional(readOnly = true)
	public List<ClienteDTO> listarPorTransportista() {
		return listarTodos();
	}
	
	 @Override
	 public Page<ClienteDTO> buscar(String q, int page, int size) {
		 String term = (q == null) ? "" : q.trim();
		 Pageable pageable = PageRequest.of(page, size, Sort.by("nombre").ascending());

		 // ===== INICIO CAMBIO NUEVO =====
		 if (tenant.isAdmin()) {
			 return clienteRepository.findByNombreContainingIgnoreCase(term, pageable)
					 .map(clienteMapper::toDTO);
		 }

		 Long tid = tenant.currentTransportistaIdRequired();
		 return clienteRepository.findByTransportista_IdAndNombreContainingIgnoreCase(tid, term, pageable)
				 .map(clienteMapper::toDTO);
		 // ===== FIN CAMBIO NUEVO =====
	 }
}
