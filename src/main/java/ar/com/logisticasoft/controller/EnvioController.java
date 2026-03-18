package ar.com.logisticasoft.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import ar.com.logisticasoft.dto.EnvioDTO;
import ar.com.logisticasoft.dto.EnvioTrackingDTO;
import ar.com.logisticasoft.security.UserPrincipal;
import ar.com.logisticasoft.service.EnvioService;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/envios")
public class EnvioController {

    private final EnvioService envioService;

    public EnvioController(EnvioService envioService) {
        this.envioService = envioService;
    }

    // Listar todos los envíos
    @PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/all")
    public ResponseEntity<List<EnvioDTO>> listarTodos() {
        List<EnvioDTO> envios = envioService.listarTodos();
        return ResponseEntity.ok(envios);
    }

    // Buscar envío por ID
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<EnvioDTO> buscarPorId(@PathVariable Long id) {
        EnvioDTO envio = envioService.buscarPorId(id);
        if (envio != null) {
            return ResponseEntity.ok(envio);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/tracking/{nroSeguimiento}")
    public ResponseEntity<EnvioTrackingDTO> tracking(@PathVariable String nroSeguimiento) {
        EnvioTrackingDTO envio = envioService.buscarTrackingPorNroSeguimiento(nroSeguimiento);
        if (envio != null) {
            return ResponseEntity.ok(envio);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Nuevo endpoint: deriva el TID del token
    @GetMapping
    public ResponseEntity<List<EnvioDTO>> listarMisEnvios(
        @AuthenticationPrincipal UserPrincipal principal) {

      var envios = envioService.listarPorTransportista();
      if (envios.isEmpty()) return ResponseEntity.noContent().build();
      return ResponseEntity.ok(envios);
    }

    // (Opcional) Endpoint viejo pero validado
    //@PreAuthorize("#transportistaId == principal.transportistaId() or hasRole('ADMIN')")
    //@GetMapping("/transportista/{transportistaId}")
    //public ResponseEntity<List<EnvioDTO>> listarPorTransportista(@PathVariable Long transportistaId) {
    //  var envios = envioService.listarPorTransportista(transportistaId);
    //  if (envios.isEmpty()) return ResponseEntity.noContent().build();
    //  return ResponseEntity.ok(envios);
    //}

    // Crear un nuevo envío
    @PostMapping
    public ResponseEntity<EnvioDTO> crear(@RequestBody EnvioDTO dto) {
    	// Nos aseguramos que el número de seguimiento venga vacío
        //dto.setNroSeguimiento(null);
        EnvioDTO guardado = envioService.guardar(dto);
        return ResponseEntity.ok(guardado);
    }

    // Modificar un envío existente
    @PutMapping("/{id}")
    public ResponseEntity<EnvioDTO> modificar(@PathVariable Long id, @RequestBody EnvioDTO dto) {
    	 // No permitir modificar el número de seguimiento manualmente
        dto.setNroSeguimiento(null);
        EnvioDTO actualizado = envioService.modificar(id, dto);
        return ResponseEntity.ok(actualizado);
    }
    
    public record CambiarEstadoReq(Long estadoId) {}
    // Modificar un envío existente
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Void> cambiarEstado(@PathVariable Long id, @RequestBody CambiarEstadoReq req) {
        envioService.cambiarEstado(id, req.estadoId());
        return ResponseEntity.noContent().build();
    }
}
