package ar.com.logisticasoft.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ar.com.logisticasoft.dto.ProvinciaDTO;
import ar.com.logisticasoft.service.ProvinciaService;
import lombok.RequiredArgsConstructor;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/provincias")
@RequiredArgsConstructor
public class ProvinciaController {
	
	  private final ProvinciaService provinciaService;

	  @GetMapping
	  public List<ProvinciaDTO> listar(@RequestParam(required = false) Long paisId) {
	    return provinciaService.listar(paisId);
	  }
}
