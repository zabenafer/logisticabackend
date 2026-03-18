package ar.com.logisticasoft.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.com.logisticasoft.entity.SecuenciaEnvio;

public interface SecuenciaEnvioRepository extends JpaRepository<SecuenciaEnvio, Long> {
    Optional<SecuenciaEnvio> findByTransportistaId(Long transportistaId);
}
