package ar.com.logisticasoft.security.clerk;

import ar.com.logisticasoft.entity.AuthProvider;
import ar.com.logisticasoft.entity.UserAccount;
import ar.com.logisticasoft.repository.UserAccountRepository;
import ar.com.logisticasoft.security.UserPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class ClerkAuthFilter extends OncePerRequestFilter {

    private final JwtDecoder clerkJwtDecoder;
    private final UserAccountRepository userRepo;
    private final List<String> allowedOrigins;

    public ClerkAuthFilter(
            JwtDecoder clerkJwtDecoder,
            UserAccountRepository userRepo,
            @Value("${clerk.allowed-origins}") List<String> allowedOrigins
    ) {
        this.clerkJwtDecoder = clerkJwtDecoder;
        this.userRepo = userRepo;
        this.allowedOrigins = allowedOrigins.stream()
                .map(String::trim)
                .filter(origin -> !origin.isBlank())
                .toList();
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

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

        org.springframework.security.oauth2.jwt.Jwt clerkJwt;

        try {
            clerkJwt = clerkJwtDecoder.decode(token);
        } catch (JwtException ex) {
            chain.doFilter(request, response);
            return;
        }

        String azp = clerkJwt.getClaimAsString("azp");

        if (azp != null && !allowedOrigins.contains(azp)) {
            chain.doFilter(request, response);
            return;
        }

        String clerkUserId = clerkJwt.getSubject();
        String email = extractEmail(clerkJwt);

        Optional<UserAccount> optUser = resolveLocalUser(clerkUserId, email);

        if (optUser.isEmpty() || !optUser.get().isEnabled()) {
            chain.doFilter(request, response);
            return;
        }

        UserAccount user = optUser.get();

        var authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .collect(Collectors.toList());

        Long transportistaId = user.getTransportista() != null
                ? user.getTransportista().getId()
                : null;

        String username = user.getUsername() != null
                ? user.getUsername()
                : user.getEmail();

        Long clienteId = user.getCliente() != null
                ? user.getCliente().getId()
                : null;

        var principal = new UserPrincipal(
                user.getId(),
                username,
                transportistaId,
                clienteId,
                user.getRoles()
        );

        var authentication = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                authorities
        );

        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        chain.doFilter(request, response);
    }

    private Optional<UserAccount> resolveLocalUser(String clerkUserId, String email) {
        Optional<UserAccount> userByClerkId = userRepo.findByClerkUserId(clerkUserId);

        if (userByClerkId.isPresent()) {
            return userByClerkId;
        }

        if (email == null || email.isBlank()) {
            return Optional.empty();
        }

        Optional<UserAccount> userByEmail = userRepo.findByEmail(email);

        if (userByEmail.isEmpty()) {
            return Optional.empty();
        }

        UserAccount user = userByEmail.get();

        if (user.getClerkUserId() == null || user.getClerkUserId().isBlank()) {
            user.setClerkUserId(clerkUserId);
            user.setAuthProvider(AuthProvider.CLERK);
            userRepo.save(user);
        }

        return Optional.of(user);
    }

    private String extractEmail(org.springframework.security.oauth2.jwt.Jwt clerkJwt) {
        String email = clerkJwt.getClaimAsString("email");

        if (email != null && !email.isBlank()) {
            return email;
        }

        String primaryEmail = clerkJwt.getClaimAsString("primary_email_address");

        if (primaryEmail != null && !primaryEmail.isBlank()) {
            return primaryEmail;
        }
        return null;
    }
}