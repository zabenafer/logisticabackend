package ar.com.logisticasoft.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ar.com.logisticasoft.dto.EnvioEventoDTO;
import ar.com.logisticasoft.service.EnvioEventoService;

@RestController
@RequestMapping("/api/envio-eventos")
public class EnvioEventoController {

    private final EnvioEventoService envioEventoService;

    public EnvioEventoController(EnvioEventoService envioEventoService) {
        this.envioEventoService = envioEventoService;
    }

    @GetMapping("/{envioId}")
    public ResponseEntity<List<EnvioEventoDTO>> listarEventos(@PathVariable Long envioId) {
        List<EnvioEventoDTO> eventos = envioEventoService.listarPorEnvio(envioId);
        return ResponseEntity.ok(eventos);
    }

    @PostMapping("/{envioId}")
    public ResponseEntity<EnvioEventoDTO> registrarEvento(@PathVariable Long envioId,
                                                          @RequestBody EnvioEventoDTO dto) {
        EnvioEventoDTO registrado = envioEventoService.registrarEvento(dto, envioId);
        return ResponseEntity.ok(registrado);
    }
}
