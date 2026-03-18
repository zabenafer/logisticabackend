package ar.com.logisticasoft.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import ar.com.logisticasoft.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long>{
	Optional<Cliente> findByNombre(String nombre);
	Optional<Cliente> findByIdAndTransportista_Id(Long id, Long tid);
	boolean existsByIdAndTransportista_Id(Long id, Long tid);
	void deleteByIdAndTransportista_Id(Long id, Long tid);
	List<Cliente> findByTransportistaId(Long tid);
	Page<Cliente> findByNombreContainingIgnoreCase(String q, Pageable pageable);
    Page<Cliente> findByTransportista_IdAndNombreContainingIgnoreCase(Long tid, String q, Pageable pageable);
}
