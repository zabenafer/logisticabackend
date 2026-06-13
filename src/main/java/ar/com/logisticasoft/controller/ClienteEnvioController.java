package ar.com.logisticasoft.controller;

import ar.com.logisticasoft.dto.ClienteEnvioResumenDTO;
import ar.com.logisticasoft.dto.EnvioDTO;
import ar.com.logisticasoft.security.UserPrincipal;
import ar.com.logisticasoft.service.EnvioService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/clientes/me/envios")
public class ClienteEnvioController {

    private final EnvioService envioService;

    public ClienteEnvioController(EnvioService envioService) {
        this.envioService = envioService;
    }

    // Listar todos los envíos
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE')")
    @GetMapping
    public ResponseEntity<List<ClienteEnvioResumenDTO>> listarMisEnvios(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal.clienteId() == null) {
            return ResponseEntity.status(403).build();
        }
        List<ClienteEnvioResumenDTO> envios = envioService.listarResumenPorCliente(principal.clienteId());
        return ResponseEntity.ok(envios);
    }

    // Listar solo un envio de un cliente.
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE')")
    @GetMapping("/{id}")
    public ResponseEntity<EnvioDTO> buscarMiEnvioPorId(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        if (principal.clienteId() == null) {
            return ResponseEntity.status(403).build();
        }
        EnvioDTO envio = envioService.buscarPorIdYCliente(id, principal.clienteId());
        if (envio == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(envio);
    }

    // Buscar por nroSeguimiento de un cliente.
    @GetMapping("/numero/{numeroSeguimiento}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE')")
    public ResponseEntity<EnvioDTO> buscarMiEnvioPorNumero(
            @PathVariable String numeroSeguimiento,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        if (principal.clienteId() == null) {
            return ResponseEntity.status(403).build();
        }
        EnvioDTO envio = envioService.buscarPorNumeroYCliente(
                numeroSeguimiento,
                principal.clienteId()
        );
        if (envio == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(envio);
    }
}
