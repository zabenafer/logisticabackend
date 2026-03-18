package ar.com.logisticasoft.service;

import java.util.List;

import org.springframework.data.domain.Page;

import ar.com.logisticasoft.dto.ClienteDTO;

public interface ClienteService {
	List<ClienteDTO> listarTodos();
	ClienteDTO buscarPorId(Long id);
    // ✅ Nuevo método
    List<ClienteDTO> listarPorTransportista();
	ClienteDTO guardar(ClienteDTO dto);
	ClienteDTO modificar(Long id, ClienteDTO dto);
	boolean eliminar(Long id);
	Page<ClienteDTO> buscar(String q, int page, int size);
}
