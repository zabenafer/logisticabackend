package ar.com.logisticasoft.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.com.logisticasoft.entity.Cliente;
import ar.com.logisticasoft.entity.Envio;

public interface EnvioRepository extends JpaRepository<Envio, Long> {
	Optional<Envio> findByNroSeguimiento(String nroSeguimiento);
	Optional<Envio> findByIdAndTransportista_Id(Long id, Long tid);
	List<Envio> findByTransportistaIdOrderByFechaCreacionDesc(Long tid);
	boolean existsByIdAndTransportista_Id(Long id, Long tid);
	void deleteByIdAndTransportista_Id(Long id, Long tid);
	// Cliente autenticado
	List<Envio> findByCliente_IdOrderByFechaCreacionDesc(Long clienteId);

	Optional<Envio> findByIdAndCliente_Id(Long id, Long clienteId);

	Optional<Envio> findByNroSeguimientoAndCliente_Id(String nroSeguimiento, Long clienteId);
}
