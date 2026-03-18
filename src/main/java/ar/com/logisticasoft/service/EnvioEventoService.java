package ar.com.logisticasoft.service;

import java.util.List;

import ar.com.logisticasoft.dto.EnvioEventoDTO;

public interface EnvioEventoService {
    List<EnvioEventoDTO> listarPorEnvio(Long envioId);
    EnvioEventoDTO registrarEvento(EnvioEventoDTO dto, Long envioId);
}