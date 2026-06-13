package ar.com.logisticasoft.service;

import java.util.List;

import ar.com.logisticasoft.dto.ClienteEnvioResumenDTO;
import ar.com.logisticasoft.dto.EnvioDTO;
import ar.com.logisticasoft.dto.EnvioTrackingDTO;

public interface EnvioService {

	List<EnvioDTO> listarTodos();

	EnvioDTO buscarPorId(Long id);

	EnvioTrackingDTO buscarTrackingPorNroSeguimiento(String nroSeguimiento);

	List<EnvioDTO> listarPorTransportista();

	List<ClienteEnvioResumenDTO> listarResumenPorCliente(Long clienteId);

	EnvioDTO buscarPorIdYCliente(Long id, Long clienteId);

	EnvioDTO buscarPorNumeroYCliente(String numeroSeguimiento, Long clienteId);

	EnvioDTO guardar(EnvioDTO dto);

	EnvioDTO modificar(Long id, EnvioDTO dto);

	void cambiarEstado(Long id, Long estadoId);

	boolean eliminar(Long id, EnvioDTO dto);
}
