package ar.com.logisticasoft.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.com.logisticasoft.entity.Provincia;

public interface ProvinciaRepository extends JpaRepository<Provincia, Long>{
	  List<Provincia> findAllByOrderByNombreAsc();
	  List<Provincia> findByPais_IdOrderByNombreAsc(Long paisId);
}
