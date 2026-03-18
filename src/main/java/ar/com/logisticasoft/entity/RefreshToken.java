package ar.com.logisticasoft.entity;

import java.time.Instant;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "refresh_token", indexes = {
  @Index(name = "idx_rt_jti", columnList = "jti", unique = true),
  @Index(name = "idx_rt_user", columnList = "user_id")
})
@Data
public class RefreshToken {
	  @Id @GeneratedValue(strategy = GenerationType
			  .IDENTITY)
	  private Long id;

	  // Identificador único del token (claim jti)
	  @Column(nullable = false, unique = true)
	  private String jti;

	  // Guardá sólo HASH del token (por si hay fuga de BD)
	  @Column(name = "token_hash", nullable = false, length = 64)
	  private String tokenHash;

	  @ManyToOne(optional = false)
	  @JoinColumn(name = "user_id")
	  private UserAccount user;

	  private Instant issuedAt;
	  private Instant expiresAt;

	  private Instant revokedAt;
	  private String replacedByJti;          // para rotación
	  private String familyId;               // opcional: agrupa sesiones
	  private String userAgent;              // opcional
	  private String ip;                     // opcional
	  // getters/setters...
}
