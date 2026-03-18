package ar.com.logisticasoft.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.com.logisticasoft.dto.EnvioEventoDTO;
import ar.com.logisticasoft.entity.Envio;
import ar.com.logisticasoft.entity.EnvioEvento;
import ar.com.logisticasoft.entity.EstadoEnvio;
import ar.com.logisticasoft.mapper.EnvioEventoMapper;
import ar.com.logisticasoft.repository.EnvioEventoRepository;
import ar.com.logisticasoft.repository.EnvioRepository;
import ar.com.logisticasoft.repository.EstadoEnvioRepository;
import ar.com.logisticasoft.service.EnvioEventoService;

@Service
public class EnvioEventoServiceImpl implements EnvioEventoService{

    private final EnvioEventoRepository envioEventoRepository;
    private final EnvioRepository envioRepository;
    private final EstadoEnvioRepository estadoEnvioRepository;
    private final EnvioEventoMapper envioEventoMapper;

    public EnvioEventoServiceImpl(EnvioEventoRepository envioEventoRepository,
                                 EnvioRepository envioRepository,
                                 EstadoEnvioRepository estadoEnvioRepository,
                                 EnvioEventoMapper envioEventoMapper) {
        this.envioEventoRepository = envioEventoRepository;
        this.envioRepository = envioRepository;
        this.estadoEnvioRepository = estadoEnvioRepository;
        this.envioEventoMapper = envioEventoMapper;
    }
    

    @Override
    @Transactional(readOnly = true)
    public List<EnvioEventoDTO> listarPorEnvio(Long envioId) {
        Envio envio = envioRepository.findById(envioId)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado con id " + envioId));

        return envio.getEventos()
                .stream()
                .map(envioEventoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EnvioEventoDTO registrarEvento(EnvioEventoDTO dto, Long envioId) {
        Envio envio = envioRepository.findById(envioId)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado con id " + envioId));

        EstadoEnvio estado = estadoEnvioRepository.findById(dto.getEstadoId())
                .orElseThrow(() -> new RuntimeException("Estado no encontrado con id " + dto.getEstadoId()));

        EnvioEvento evento = new EnvioEvento();
        evento.setEnvio(envio);
        evento.setEstado(estado);
        evento.setObservacion(dto.getObservacion());
        evento.setFechaHora(dto.getFechaHora() != null ? dto.getFechaHora() : LocalDateTime.now());

        EnvioEvento guardado = envioEventoRepository.save(evento);
        return envioEventoMapper.toDTO(guardado);
    }
}
