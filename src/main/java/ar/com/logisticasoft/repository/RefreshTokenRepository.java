package ar.com.logisticasoft.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.com.logisticasoft.entity.RefreshToken;


public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
	  Optional<RefreshToken> findByJti(String jti);
	  Optional<RefreshToken> findByJtiAndRevokedAtIsNull(String jti);
	  // Para tope absoluto (inicio de la familia de sesión)
	  Optional<RefreshToken> findFirstByFamilyIdOrderByIssuedAtAsc(String familyId);
}
