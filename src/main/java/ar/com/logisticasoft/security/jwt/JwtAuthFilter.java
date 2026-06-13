package ar.com.logisticasoft.security.jwt;

import java.io.IOException;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import ar.com.logisticasoft.repository.UserAccountRepository;
import ar.com.logisticasoft.security.UserPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter{
  private final JwtService jwtService;
  private final UserAccountRepository userRepo;

  public JwtAuthFilter(JwtService jwtService, UserAccountRepository userRepo) {
    this.jwtService = jwtService;
    this.userRepo = userRepo;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
	  
    // Evitar reprocesar si ya hay auth
    if (SecurityContextHolder.getContext().getAuthentication() != null) {
      chain.doFilter(request, response);
      return;
    }

    String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (auth == null || !auth.startsWith("Bearer ")) {
      chain.doFilter(request, response);
      return;
    }

    String token = auth.substring(7);
    if (!jwtService.isValid(token)) {
      chain.doFilter(request, response);
      return;
    }

    Long userId = Long.valueOf(jwtService.getSubject(token));
    var optUser = userRepo.findById(userId);
    if (optUser.isEmpty() || !optUser.get().isEnabled()) {
      chain.doFilter(request, response);
      return;
    }

    var user = optUser.get();

    var authorities = user.getRoles().stream()
        .map(r -> new SimpleGrantedAuthority("ROLE_" + r.name()))
        .collect(Collectors.toList());

    Long transportistaId = user.getTransportista() != null
            ? user.getTransportista().getId()
            : null;
    Long clienteId = user.getCliente() != null
            ? user.getCliente().getId()
            : null;

    var principal = new UserPrincipal(
        user.getId(),
        user.getUsername(),
            transportistaId,
            clienteId,
        user.getRoles()
    );

    var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
    SecurityContextHolder.getContext().setAuthentication(authentication);

    chain.doFilter(request, response);
  }
}
