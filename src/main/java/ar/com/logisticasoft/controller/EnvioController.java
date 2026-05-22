package ar.com.logisticasoft.controller;

import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import ar.com.logisticasoft.dto.EnvioDTO;
import ar.com.logisticasoft.dto.EnvioTrackingDTO;
import ar.com.logisticasoft.security.UserPrincipal;
import ar.com.logisticasoft.service.EnvioService;

@Slf4j
@RestController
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

    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA','OPERADOR')")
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

    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA','OPERADOR')")
    @GetMapping
    public ResponseEntity<List<EnvioDTO>> listarMisEnvios() {
        var envios = envioService.listarPorTransportista();
        if (envios.isEmpty()) return ResponseEntity.noContent().build();
        log.info("Response Envio: " + envios);
        return ResponseEntity.ok(envios);
    }

    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA')")
    @PostMapping
    public ResponseEntity<EnvioDTO> crear(@RequestBody EnvioDTO dto) {
        EnvioDTO guardado = envioService.guardar(dto);
        return ResponseEntity.ok(guardado);
    }

    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA')")
    @PutMapping("/{id}")
    public ResponseEntity<EnvioDTO> modificar(@PathVariable Long id, @RequestBody EnvioDTO dto) {
        dto.setNroSeguimiento(null);
        dto.setTransportistaId(null);
        EnvioDTO actualizado = envioService.modificar(id, dto);
        return ResponseEntity.ok(actualizado);
    }
    
    public record CambiarEstadoReq(Long estadoId) {}
    // Modificar un envío existente
    @PreAuthorize("hasAnyRole('ADMIN','ADMIN_TRANSPORTISTA')")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Void> cambiarEstado(@PathVariable Long id, @RequestBody CambiarEstadoReq req) {
        envioService.cambiarEstado(id, req.estadoId());
        return ResponseEntity.noContent().build();
    }
}
