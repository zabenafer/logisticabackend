package ar.com.logisticasoft.service;

import java.util.List;

import ar.com.logisticasoft.dto.TransportistaDTO;

public interface TransportistaService {
	List<TransportistaDTO> listarTodos();
	TransportistaDTO findById(Long id);
	TransportistaDTO guardar(TransportistaDTO dto);
	TransportistaDTO modificar(Long id, TransportistaDTO dto);
	boolean eliminar(Long id);
}
