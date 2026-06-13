package ar.com.logisticasoft.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import ar.com.logisticasoft.dto.ClienteEnvioResumenDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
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
    private final SecuenciaEnvioService secuenciaEnvioService;

    public EnvioServiceImpl(EnvioRepository envioRepository,
                            EnvioMapper envioMapper,
                            ClienteRepository clienteRepository,
                            TransportistaRepository transportistaRepository,
                            EstadoEnvioRepository estadoEnvioRepository,
                            LocalidadRepository localidadRepository,
                            EnvioEventoRepository envioEventoRepository,
                            EnvioTrackingMapper envioTrackingMapper,
                            EmailServiceImpl emailServiceImpl,
                            TenantContext tenant,
                            SecuenciaEnvioService secuenciaEnvioService) {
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
        this.secuenciaEnvioService = secuenciaEnvioService;
    }

    private Long resolveTransportistaIdParaCrear(EnvioDTO dto) {
        if (tenant.isAdmin()) {
            if (dto.getTransportistaId() == null) {
                throw new IllegalArgumentException("Para ADMIN, transportistaId es obligatorio al crear un envío");
            }
            return dto.getTransportistaId();
        }
        return tenant.currentTransportistaIdRequired();
    }

    private Envio buscarEnvioEnAmbito(Long id) {
        if (tenant.isAdmin()) {
            return envioRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Envío no encontrado con id " + id));
        }

        Long tid = tenant.currentTransportistaIdRequired();
        return envioRepository.findByIdAndTransportista_Id(id, tid)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado con id " + id));
    }

    private Cliente buscarClienteDelTransportista(Long clienteId, Long transportistaId) {
        return clienteRepository.findByIdAndTransportista_Id(clienteId, transportistaId)
                .orElseThrow(() -> new RuntimeException(
                        "Cliente no encontrado con id " + clienteId + " para el transportista " + transportistaId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnvioDTO> listarTodos() {
        if (tenant.isAdmin()) {
            return envioRepository.findAll(Sort.by(Sort.Direction.ASC, "fechaCreacion")).stream()
                    .map(envioMapper::toDTO)
                    .collect(Collectors.toList());
        }
        return listarPorTransportista();
    }

    @Override
    @Transactional(readOnly = true)
    public EnvioDTO buscarPorId(Long id) {
        if (tenant.isAdmin()) {
            return envioRepository.findById(id)
                    .map(envioMapper::toDTO)
                    .orElse(null);
        }
        Long tid = tenant.currentTransportistaIdRequired();
        return envioRepository.findByIdAndTransportista_Id(id, tid)
                .map(envioMapper::toDTO)
                .orElse(null);
    }

    @Override
    @Transactional
    public EnvioDTO guardar(EnvioDTO dto) {
        Long tid = tenant.currentTransportistaId();

        if (dto.getClienteId() == null) {
            throw new RuntimeException("clienteId es obligatorio");
        }
        if (dto.getEstadoId() == null) {
            throw new RuntimeException("estadoId es obligatorio");
        }
        Cliente cliente = buscarClienteDelTransportista(dto.getClienteId(), tid);

        Transportista transportista = transportistaRepository.findById(tid)
                .orElseThrow(() -> new RuntimeException("Transportista no encontrado con id " + tid));

        EstadoEnvio estado = estadoEnvioRepository.findById(dto.getEstadoId())
                .orElseThrow(() -> new RuntimeException("Estado no encontrado con id " + dto.getEstadoId()));

        Envio envio = envioMapper.toEntity(dto);
        envio.setCliente(cliente);
        envio.setTransportista(transportista);
        envio.setEstadoActual(estado);

        String nroSeguimiento = secuenciaEnvioService.generarNumeroSeguimiento(transportista);
        envio.setNroSeguimiento(nroSeguimiento);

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
        Envio guardado = envioRepository.save(envio);
        EnvioEvento evento = new EnvioEvento();
        evento.setEnvio(guardado);
        evento.setEstado(guardado.getEstadoActual());
        evento.setFechaHora(LocalDateTime.now());
        evento.setObservacion("Envio creado con estado inicial: " + guardado.getEstadoActual().getNombre());
        envioEventoRepository.save(evento);
        
        emailServiceImpl.enviarMail(
                guardado.getTransportista(),
                guardado.getCliente().getEmail(),
        		"Nuevo Envío Creado - " + guardado.getNroSeguimiento(),
        		"Estimado cliente, su envío fue generado.\n\nNúmero de seguimiento: " 
        			    + guardado.getNroSeguimiento() + "\nEstado: " + guardado.getEstadoActual().getNombre());

        return envioMapper.toDTO(guardado);
    }

    @Override
    @Transactional
    public EnvioDTO modificar(Long id, EnvioDTO dto) {

        Envio existente = buscarEnvioEnAmbito(id);
        EstadoEnvio estadoPrevio = existente.getEstadoActual();
        EstadoEnvio nuevoEstado = null;
        boolean cambioEstado = false;

        if (dto.getHoraEntregaDesde() != null) existente.setHoraEntregaDesde(dto.getHoraEntregaDesde());
        if (dto.getHoraEntregaHasta() != null) existente.setHoraEntregaHasta(dto.getHoraEntregaHasta());
        if (dto.getDireccionOrigen() != null) existente.setDireccionOrigen(dto.getDireccionOrigen());
        if (dto.getDireccionDestino() != null) existente.setDireccionDestino(dto.getDireccionDestino());    
	    if (dto.getPrecio() != null) existente.setPrecio(dto.getPrecio());
	    if (dto.getCantidad() != null) existente.setCantidad(dto.getCantidad());

        if (dto.getClienteId() != null) {
            Long tidDelEnvio = existente.getTransportista().getId();
            Cliente cliente = buscarClienteDelTransportista(dto.getClienteId(), tidDelEnvio);
            existente.setCliente(cliente);
        }

        if (dto.getTransportistaId() != null) {
            Transportista transportista = transportistaRepository.findById(dto.getTransportistaId())
                    .orElseThrow(() -> new RuntimeException("Transportista no encontrado con id " + dto.getTransportistaId()));
            existente.setTransportista(transportista);
        }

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

        if (dto.getEstadoId() != null) {
            Long estadoActualId = (estadoPrevio != null) ? estadoPrevio.getId() : null;

            if (estadoActualId == null || !estadoActualId.equals(dto.getEstadoId())) {
                nuevoEstado = estadoEnvioRepository.findById(dto.getEstadoId())
                        .orElseThrow(() -> new RuntimeException(
                                "Estado no encontrado con id " + dto.getEstadoId()));

                existente.setEstadoActual(nuevoEstado);
                cambioEstado = true;
            }
        }
        existente.setFechaActualizacion(LocalDateTime.now());

        Envio actualizado = envioRepository.save(existente);

        if (cambioEstado) {
            EnvioEvento evento = new EnvioEvento();
            evento.setEnvio(actualizado);
            evento.setEstado(nuevoEstado);
            evento.setFechaHora(LocalDateTime.now());

            if (estadoPrevio != null) {
                evento.setObservacion("Cambio de estado de " + estadoPrevio.getNombre() + " a " + nuevoEstado.getNombre());
            } else {
                evento.setObservacion("Cambio de estado a " + nuevoEstado.getNombre());
            }

            envioEventoRepository.save(evento);

            emailServiceImpl.enviarMail(
                    actualizado.getTransportista(),
                    actualizado.getCliente().getEmail(),
                    "Actualización de Envío - " + actualizado.getNroSeguimiento(),
                    "Su envío cambió de estado a: " + nuevoEstado.getNombre()
            );
        }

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

    @Override
    @Transactional
    public void cambiarEstado(Long id, Long estadoId) {
        Envio existente = buscarEnvioEnAmbito(id);

        EstadoEnvio nuevoEstado = estadoEnvioRepository.findById(estadoId)
                .orElseThrow(() -> new RuntimeException("Estado no encontrado con id " + estadoId));

        EstadoEnvio estadoPrevio = existente.getEstadoActual();

        if (estadoPrevio != null && estadoPrevio.getId().equals(nuevoEstado.getId())) {
            return;
        }

        existente.setEstadoActual(nuevoEstado);
        existente.setFechaActualizacion(LocalDateTime.now());
        envioRepository.save(existente);

        EnvioEvento evento = new EnvioEvento();
        evento.setEnvio(existente);
        evento.setEstado(nuevoEstado);
        evento.setFechaHora(LocalDateTime.now());

        if (estadoPrevio != null) {
            evento.setObservacion("Cambio de estado de " + estadoPrevio.getNombre() + " a " + nuevoEstado.getNombre());
        } else {
            evento.setObservacion("Cambio de estado a " + nuevoEstado.getNombre());
        }

        envioEventoRepository.save(evento);

        emailServiceImpl.enviarMail(
                existente.getTransportista(),
                existente.getCliente().getEmail(),
                "Actualización de Envío - " + existente.getNroSeguimiento(),
                "Su envío cambió de estado a: " + nuevoEstado.getNombre()
        );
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
        List<Envio> envios;
        if (tenant.isAdmin()) {
            envios = envioRepository.findAll(Sort.by(Sort.Direction.ASC, "fechaCreacion"));
        } else {
            Long tid = tenant.currentTransportistaIdRequired();
            envios = envioRepository.findByTransportistaIdOrderByFechaCreacionDesc(tid);
        }
        return envios.stream()
                .map(envioMapper::toDTO)
                .collect(Collectors.toList());
	}

    @Override
    @Transactional(readOnly = true)
    public List<ClienteEnvioResumenDTO> listarResumenPorCliente(Long clienteId) {
        return envioRepository.findByCliente_IdOrderByFechaCreacionDesc(clienteId)
                .stream()
                .map(envioMapper::toClienteResumenDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EnvioDTO buscarPorIdYCliente(Long id, Long clienteId) {
        return envioRepository.findByIdAndCliente_Id(id, clienteId)
                .map(envioMapper::toDTO)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public EnvioDTO buscarPorNumeroYCliente(String numeroSeguimiento, Long clienteId) {
        return envioRepository.findByNroSeguimientoAndCliente_Id(numeroSeguimiento, clienteId)
                .map(envioMapper::toDTO)
                .orElse(null);
    }
}