package ar.com.logisticasoft.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.com.logisticasoft.entity.EmailError;

public interface EmailErrorRepository extends JpaRepository<EmailError, Long> {

}
