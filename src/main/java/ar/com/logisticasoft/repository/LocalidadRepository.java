package ar.com.logisticasoft.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import ar.com.logisticasoft.entity.Localidad;

public interface LocalidadRepository extends JpaRepository<Localidad, Long>{
	  Page<Localidad> findByNombreContainingIgnoreCase(String q, Pageable pageable);
	  Page<Localidad> findByProvincia_IdAndNombreContainingIgnoreCase(Long provinciaId, String q, Pageable pageable);
}
