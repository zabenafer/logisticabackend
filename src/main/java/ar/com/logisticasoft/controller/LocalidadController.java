package ar.com.logisticasoft.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ar.com.logisticasoft.dto.LocalidadDTO;
import ar.com.logisticasoft.service.LocalidadService;
import lombok.RequiredArgsConstructor;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/localidades")
@RequiredArgsConstructor
public class LocalidadController {
	
	private final LocalidadService localidadService;
	
	
	// GET /api/localidades?q=vil&provinciaId=5&page=0&size=10
	  @GetMapping
	  public ResponseEntity<List<LocalidadDTO>> buscar(
	      @RequestParam(defaultValue = "") String q,
	      @RequestParam(required = false) Long provinciaId,
	      @RequestParam(defaultValue = "0") int page,
	      @RequestParam(defaultValue = "10") int size
	  ) {
	    Page<LocalidadDTO> result = localidadService.buscar(q, provinciaId, page, size);
	    return ResponseEntity.ok()
	        .header("X-Total-Count", String.valueOf(result.getTotalElements()))
	        .body(result.getContent());
	  }
	
	  @GetMapping("/{id}")
	  public LocalidadDTO porId(@PathVariable Long id) {
	    return localidadService.buscarPorId(id);
	  }
}
