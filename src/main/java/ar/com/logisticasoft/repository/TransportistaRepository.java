package ar.com.logisticasoft.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.com.logisticasoft.entity.Transportista;

public interface TransportistaRepository extends JpaRepository<Transportista, Long>{
	Optional<Transportista> findByNombre(String nombre);
}
