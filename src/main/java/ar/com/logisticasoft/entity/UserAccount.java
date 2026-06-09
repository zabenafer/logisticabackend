package ar.com.logisticasoft.entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Data
@Entity
@Table(name = "user_account",
       uniqueConstraints = {
         @UniqueConstraint(columnNames = "username"),
         @UniqueConstraint(columnNames = "email"),
         @UniqueConstraint(columnNames = "clerk_user_id")
       })
public class UserAccount {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String username;
  @Column(nullable = false)
  private String email;
  @Column(name = "clerk_user_id")
  private String clerkUserId;

  // Hash, no texto plano
  @ToString.Exclude
  @JsonIgnore
  private String passwordHash;

  // Roles: ADMIN, OPERADOR, CHOFER, etc.
  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
  @Column(name = "role")
  @Enumerated(EnumType.STRING)
  private Set<Role> roles = new HashSet<>();

  @ManyToOne(optional = true)
  @JoinColumn(name = "transportista_id", nullable = true)
  private Transportista transportista;

  @ManyToOne(optional = true)
  @JoinColumn(name = "cliente_id", nullable = true)
  private Cliente cliente;

  @Enumerated(EnumType.STRING)
  @Column(name = "auth_provider", nullable = false)
  private AuthProvider authProvider = AuthProvider.LOCAL;

  private boolean enabled = true;
}


