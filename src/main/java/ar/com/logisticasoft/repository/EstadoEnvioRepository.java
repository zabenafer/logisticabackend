package ar.com.logisticasoft.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.com.logisticasoft.entity.EstadoEnvio;

public interface EstadoEnvioRepository extends JpaRepository<EstadoEnvio, Long>{
	Optional<EstadoEnvio> findByNombre(String nombre);
}
