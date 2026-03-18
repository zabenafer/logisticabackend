package ar.com.logisticasoft.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.com.logisticasoft.dto.EnvioDTO;
import ar.com.logisticasoft.dto.EnvioTrackingDTO;
import ar.com.logisticasoft.entity.Cliente;
import ar.com.logisticasoft.entity.Envio;
import ar.com.logisticasoft.entity.EnvioEvento;
import ar.com.logisticasoft.entity.EstadoEnvio;
import ar.com.logisticasoft.entity.Localidad;
import ar.com.logisticasoft.entity.Transportista;
import ar.com.logisticasoft.mapper.EnvioMapper;
import ar.com.logisticasoft.mapper.EnvioTrackingMapper;
import ar.com.logisticasoft.repository.ClienteRepository;
import ar.com.logisticasoft.repository.EnvioEventoRepository;
import ar.com.logisticasoft.repository.EnvioRepository;
import ar.com.logisticasoft.repository.EstadoEnvioRepository;
import ar.com.logisticasoft.repository.LocalidadRepository;
import ar.com.logisticasoft.repository.TransportistaRepository;
import ar.com.logisticasoft.security.TenantContext;
import ar.com.logisticasoft.service.EnvioService;
import ar.com.logisticasoft.service.SecuenciaEnvioService;

@Service
public class EnvioServiceImpl implements EnvioService {
	
	
	@Autowired
	private SecuenciaEnvioService secuenciaEnvioService;

    private final EnvioRepository envioRepository;
    private final EnvioMapper envioMapper;
    private final ClienteRepository clienteRepository;
    private final TransportistaRepository transportistaRepository;
    private final EstadoEnvioRepository estadoEnvioRepository;
    private final LocalidadRepository localidadRepository;
    private final EnvioEventoRepository envioEventoRepository;
    private final EnvioTrackingMapper envioTrackingMapper;
    private final EmailServiceImpl emailServiceImpl;
    private final TenantContext tenant;

    public EnvioServiceImpl(EnvioRepository envioRepository,
                            EnvioMapper envioMapper,
                            ClienteRepository clienteRepository,
                            TransportistaRepository transportistaRepository,
                            EstadoEnvioRepository estadoEnvioRepository,
                            LocalidadRepository localidadRepository,
                            EnvioEventoRepository envioEventoRepository,
                            EnvioTrackingMapper envioTrackingMapper,
                            EmailServiceImpl emailServiceImpl,
                            TenantContext tenant) {
        this.envioRepository = envioRepository;
        this.envioMapper = envioMapper;
        this.clienteRepository = clienteRepository;
        this.transportistaRepository = transportistaRepository;
        this.estadoEnvioRepository = estadoEnvioRepository;
        this.localidadRepository = localidadRepository;
        this.envioEventoRepository = envioEventoRepository;
        this.envioTrackingMapper = envioTrackingMapper;
        this.emailServiceImpl = emailServiceImpl;
        this.tenant = tenant;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnvioDTO> listarTodos() {
        return envioRepository.findAll()
                .stream()
                .map(envioMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EnvioDTO buscarPorId(Long id) {
        return envioRepository.findById(id)
                .map(envioMapper::toDTO)
                .orElse(null);
    }

    @Override
    @Transactional
    public EnvioDTO guardar(EnvioDTO dto) {
        Envio envio = envioMapper.toEntity(dto);
        Long tid = tenant.currentTransportistaId();

     // Relaciones usando IDs
        if (dto.getClienteId() != null) {
            Cliente cliente = clienteRepository.findById(dto.getClienteId())
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado con id " + dto.getClienteId()));
            envio.setCliente(cliente);
        }

        Transportista transportista = transportistaRepository.findById(tid)
                .orElseThrow(() -> new RuntimeException("Transportista no encontrado con id " + dto.getTransportistaId()));
        envio.setTransportista(transportistaRepository.getReferenceById(tid));
        
        // Generar número de seguimiento usando el transportista
        String nroSeguimiento = secuenciaEnvioService.generarNumeroSeguimiento(transportista);
        envio.setNroSeguimiento(nroSeguimiento);

        if (dto.getEstadoId() != null) {
            EstadoEnvio estado = estadoEnvioRepository.findById(dto.getEstadoId())
                    .orElseThrow(() -> new RuntimeException("Estado no encontrado con id " + dto.getEstadoId()));
            envio.setEstadoActual(estado);
        }

        if (dto.getLocalidadOrigenId() != null) {
            Localidad origen = localidadRepository.findById(dto.getLocalidadOrigenId())
                    .orElseThrow(() -> new RuntimeException("Localidad origen no encontrada con id " + dto.getLocalidadOrigenId()));
            envio.setLocalidadOrigen(origen);
        }

        if (dto.getLocalidadDestinoId() != null) {
            Localidad destino = localidadRepository.findById(dto.getLocalidadDestinoId())
                    .orElseThrow(() -> new RuntimeException("Localidad destino no encontrada con id " + dto.getLocalidadDestinoId()));
            envio.setLocalidadDestino(destino);
        }

        envio.setFechaCreacion(LocalDateTime.now());
        envio.setFechaActualizacion(LocalDateTime.now());
        
        emailServiceImpl.enviarMail(envio.getTransportista(),
        		envio.getCliente().getEmail(),
        		"Nuevo Envío Creado - " + envio.getNroSeguimiento(),
        		"Estimado cliente, su envío fue generado.\n\nNúmero de seguimiento: " 
        			    + envio.getNroSeguimiento() + "\nEstado: " + envio.getEstadoActual().getNombre());

        Envio guardado = envioRepository.save(envio);
        // Crear evento inicial
        if (guardado.getEstadoActual() != null) {
            EnvioEvento evento = new EnvioEvento();
            evento.setEnvio(guardado);
            evento.setEstado(guardado.getEstadoActual());
            evento.setFechaHora(LocalDateTime.now());
            evento.setObservacion("Envio creado con estado inicial: " + guardado.getEstadoActual().getNombre());
            envioEventoRepository.save(evento);
        }
        return envioMapper.toDTO(guardado);
    }

    @Override
    @Transactional
    public EnvioDTO modificar(Long id, EnvioDTO dto) {
    	Long tid = tenant.currentTransportistaId();
        Envio existente = envioRepository.findByIdAndTransportista_Id(id, tid)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado con id " + id));

        // Campos simples
        if (dto.getHoraEntregaDesde() != null) existente.setHoraEntregaDesde(dto.getHoraEntregaDesde());
        if (dto.getHoraEntregaHasta() != null) existente.setHoraEntregaHasta(dto.getHoraEntregaHasta());
        if (dto.getDireccionOrigen() != null) existente.setDireccionOrigen(dto.getDireccionOrigen());
        if (dto.getDireccionDestino() != null) existente.setDireccionDestino(dto.getDireccionDestino());    
	    if (dto.getPrecio() != null) existente.setPrecio(dto.getPrecio());
	    if (dto.getCantidad() != null) existente.setCantidad(dto.getCantidad());

        // Relaciones usando IDs
        if (dto.getClienteId() != null) {
            Cliente cliente = clienteRepository.findById(dto.getClienteId())
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado con id " + dto.getClienteId()));
            existente.setCliente(cliente);
        }

        if (dto.getTransportistaId() != null) {
            Transportista transportista = transportistaRepository.findById(dto.getTransportistaId())
                    .orElseThrow(() -> new RuntimeException("Transportista no encontrado con id " + dto.getTransportistaId()));
            existente.setTransportista(transportista);
        }

//        if (dto.getEstadoId() != null) {
//            EstadoEnvio estado = estadoEnvioRepository.findById(dto.getEstadoId())
//                    .orElseThrow(() -> new RuntimeException("Estado no encontrado con id " + dto.getEstadoId()));
//            existente.setEstadoActual(estado);
//        }

        if (dto.getLocalidadOrigenId() != null) {
            Localidad origen = localidadRepository.findById(dto.getLocalidadOrigenId())
                    .orElseThrow(() -> new RuntimeException("Localidad origen no encontrada con id " + dto.getLocalidadOrigenId()));
            existente.setLocalidadOrigen(origen);
        }

        if (dto.getLocalidadDestinoId() != null) {
            Localidad destino = localidadRepository.findById(dto.getLocalidadDestinoId())
                    .orElseThrow(() -> new RuntimeException("Localidad destino no encontrada con id " + dto.getLocalidadDestinoId()));
            existente.setLocalidadDestino(destino);
        }
        EstadoEnvio estadoPrevio = existente.getEstadoActual();
        // Solo registrar evento si cambió el estado
        if (dto.getEstadoId() != null && !dto.getEstadoId().equals(estadoPrevio.getId())) {
            EstadoEnvio nuevoEstado = estadoEnvioRepository.findById(dto.getEstadoId())
                    .orElseThrow(() -> new RuntimeException("Estado no encontrado con id " + dto.getEstadoId()));

            existente.setEstadoActual(nuevoEstado);

            EnvioEvento evento = new EnvioEvento();
            evento.setEnvio(existente);
            evento.setEstado(nuevoEstado);
            evento.setFechaHora(LocalDateTime.now());
            evento.setObservacion("Cambio de estado de " + estadoPrevio.getNombre() + " a " + nuevoEstado.getNombre());
            
            emailServiceImpl.enviarMail(
            		existente.getTransportista(),
            		existente.getCliente().getEmail(),
            	    "Actualización de Envío - " + existente.getNroSeguimiento(),
            	    "Su envío cambió de estado a: " + existente.getEstadoActual().getNombre()
            	);
            
            envioEventoRepository.save(evento);
        }

        existente.setFechaActualizacion(LocalDateTime.now());
        Envio actualizado = envioRepository.save(existente);
        return envioMapper.toDTO(actualizado);
    }

    @Override
    @Transactional
    public boolean eliminar(Long id, EnvioDTO dto) {
	
        Envio existente = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado con id " + id));
        
        EstadoEnvio nuevoEstado = estadoEnvioRepository.findById(dto.getEstadoId())
                .orElseThrow(() -> new RuntimeException("Estado no encontrado con id " + dto.getEstadoId()));
        
        existente.setEstadoActual(nuevoEstado);
        
        envioRepository.save(existente);
        return false;
    }
    
    @Transactional
    public void cambiarEstado(Long id, Long estadoId) {
	
        Envio existente = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado con id " + id));
        
        EstadoEnvio nuevoEstado = estadoEnvioRepository.findById(estadoId)
                .orElseThrow(() -> new RuntimeException("Estado no encontrado con id " + estadoId));
        
        existente.setEstadoActual(nuevoEstado);
        existente.setFechaActualizacion(LocalDateTime.now());
        
        envioRepository.save(existente);
    }

	@Override
	public EnvioTrackingDTO buscarTrackingPorNroSeguimiento(String nroSeguimiento) {
        return envioRepository.findByNroSeguimiento(nroSeguimiento)
                .map(envioTrackingMapper::toDTO)
                .orElse(null);
    }
	
	@Override	
	@Transactional(readOnly = true)
	public List<EnvioDTO> listarPorTransportista() {
		Long tid = tenant.currentTransportistaId();
		List<Envio> envios = envioRepository.findByTransportistaIdOrderByFechaCreacionDesc(tid);
        return envios.stream()
                .map(envioMapper::toDTO)
                .collect(Collectors.toList());
	}
}