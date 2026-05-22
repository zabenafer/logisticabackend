package ar.com.logisticasoft.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ar.com.logisticasoft.dto.ClienteDTO;
import ar.com.logisticasoft.security.UserPrincipal;
import ar.com.logisticasoft.service.ClienteService;
import ar.com.logisticasoft.service.EnvioService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
	
    private final ClienteService clienteService;
    // 🔹 Inyección por constructor (Spring lo detecta, no hace falta @Autowired)
    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }
																																																																										
    @PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/all")
	public List<ClienteDTO> listarTodos() {
		return clienteService.listarTodos();
	}

    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA','OPERADOR')")
    @GetMapping("/{id}")
    public ResponseEntity<ClienteDTO> getClienteById(@PathVariable Long id) {
    	ClienteDTO clienteDTO = clienteService.buscarPorId(id);
        if (clienteDTO != null) {
            return ResponseEntity.ok(clienteDTO);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA','OPERADOR')")
    @GetMapping
    public ResponseEntity<List<ClienteDTO>> listarMisClientes(
        @AuthenticationPrincipal UserPrincipal principal) {
      var clientes = clienteService.listarPorTransportista();
      if (clientes.isEmpty()) return ResponseEntity.noContent().build();
      return ResponseEntity.ok(clientes);
    }

    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA')")
    @PostMapping
    public ResponseEntity<ClienteDTO> createCliente(@RequestBody ClienteDTO clienteDTO) {
        try {
            ClienteDTO savedCliente = clienteService.guardar(clienteDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedCliente);
        } catch (RuntimeException e) {
            // Manejar la excepción si la localidad no se encuentra, por ejemplo
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA')")
    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> updateCliente(@PathVariable Long id, @RequestBody ClienteDTO clienteDTO) {
        try {
        	log.info("Request " + clienteDTO);
            ClienteDTO updatedCliente = clienteService.modificar(id, clienteDTO);
            if (updatedCliente != null) {
            	log.info("Response " + updatedCliente);
                return ResponseEntity.ok(updatedCliente);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            // Manejar la excepción si la localidad o el cliente no se encuentran
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Long id) {
        if (clienteService.eliminar(id)) {
            return ResponseEntity.noContent().build(); // 204 No Content
        } else {
            return ResponseEntity.notFound().build(); // 404 Not Found si no existe el cliente
        }
    }
    
	// GET /api/clientes?q=fer&transportistaId=5&page=0&size=10
    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA','OPERADOR')")
    @GetMapping("/buscarClientesAutocomplete")
	 public ResponseEntity<List<ClienteDTO>> buscar(
	     @RequestParam(defaultValue = "") String q,
	     @RequestParam(defaultValue = "0") int page,
	     @RequestParam(defaultValue = "10") int size
	 ) {
	   Page<ClienteDTO> result = clienteService.buscar(q, page, size);
	   return ResponseEntity.ok()
	       .header("X-Total-Count", String.valueOf(result.getTotalElements()))
	       .body(result.getContent());
	 }
}
