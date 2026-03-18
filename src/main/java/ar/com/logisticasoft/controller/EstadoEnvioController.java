package ar.com.logisticasoft.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.com.logisticasoft.dto.EstadoEnvioDTO;
import ar.com.logisticasoft.service.EstadoEnvioService;
import lombok.RequiredArgsConstructor;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/estados")
@RequiredArgsConstructor
public class EstadoEnvioController {
	
	  private final EstadoEnvioService estadoEnvioService;

	  @GetMapping
	  public List<EstadoEnvioDTO> listarTodos() {
	    return estadoEnvioService.listarTodos();
	  }
}
