package ar.com.logisticasoft.security;

import ar.com.logisticasoft.entity.Role;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class TenantContext {

  // ===== INICIO CAMBIO NUEVO =====
  public UserPrincipal currentUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();

    if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
      throw new AccessDeniedException("Usuario no autenticado");
    }

    return principal;
  }

  public Long currentTransportistaId() {
    return currentUser().transportistaId();
  }

  public Long currentTransportistaIdRequired() {
    Long tid = currentTransportistaId();
    if (tid == null) {
      throw new AccessDeniedException("El usuario no tiene transportista asociado");
    }
    return tid;
  }

  public boolean isAdmin() {
    return currentUser().roles().contains(Role.ADMIN);
  }

  public boolean hasRole(Role role) {
    return currentUser().roles().contains(role);
  }
  // ===== FIN CAMBIO NUEVO =====
}