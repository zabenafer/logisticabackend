package ar.com.logisticasoft.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.com.logisticasoft.dto.TransportistaDTO;
import ar.com.logisticasoft.service.TransportistaService;

@RestController
@RequestMapping("/api/transportista")
public class TransportistaController {
	
    private final TransportistaService transportistaService;

    public TransportistaController(TransportistaService transportistaService) {
        this.transportistaService = transportistaService;
    }
	
	@GetMapping
	public List<TransportistaDTO> listarTodos() {
		return transportistaService.listarTodos();
	}
	
    @GetMapping("/{id}")
    public ResponseEntity<TransportistaDTO> getTransportistaById(@PathVariable Long id) {
    	TransportistaDTO transportistaDTO = transportistaService.findById(id);
        if (transportistaDTO != null) {
            return ResponseEntity.ok(transportistaDTO);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    // 📌 Crear un Transportista nuevo
    @PostMapping
    public ResponseEntity<TransportistaDTO> createTransportista(@RequestBody TransportistaDTO transportistaDTO) {
        try {
        	TransportistaDTO savedTransportista = transportistaService.guardar(transportistaDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedTransportista);
        } catch (RuntimeException e) {
            // Manejar la excepción si la localidad no se encuentra, por ejemplo
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // 📌 Actualizar un Transportista existente
    @PutMapping("/{id}")
    public ResponseEntity<TransportistaDTO> updateTransportista(@PathVariable Long id, @RequestBody TransportistaDTO transportistaDTO) {
        try {
        	TransportistaDTO updatedTransportista = transportistaService.modificar(id, transportistaDTO);
            if (updatedTransportista != null) {
                return ResponseEntity.ok(updatedTransportista);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            // Manejar la excepción si la localidad o el cliente no se encuentran
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // 📌 Eliminar un Transportista
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransportista(@PathVariable Long id) {
        if (transportistaService.eliminar(id)) {
            return ResponseEntity.noContent().build(); // 204 No Content
        } else {
            return ResponseEntity.notFound().build(); // 404 Not Found si no existe el cliente
        }
    }
}
