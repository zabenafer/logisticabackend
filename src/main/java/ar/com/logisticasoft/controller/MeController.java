package ar.com.logisticasoft.controller;

import ar.com.logisticasoft.dto.MeDTO;
import ar.com.logisticasoft.entity.Role;
import ar.com.logisticasoft.entity.UserAccount;
import ar.com.logisticasoft.repository.UserAccountRepository;
import ar.com.logisticasoft.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class MeController {
    private final UserAccountRepository userRepo;

    public MeController(UserAccountRepository userRepo) {
        this.userRepo = userRepo;
    }

    @GetMapping("/me")
    public ResponseEntity<MeDTO> me(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No autenticado");
        }
        UserAccount user = userRepo.findById(principal.userId())
                .filter(UserAccount::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuario no encontrado o deshabilitado"
                ));
        return ResponseEntity.ok(toMeDTO(user));
    }

    private MeDTO toMeDTO(UserAccount user) {

        Long transportistaId = user.getTransportista() != null
                ? user.getTransportista().getId()
                : null;

        Long clienteId = user.getCliente() != null
                ? user.getCliente().getId()
                : null;

        Long depositoId = null; // todavía no tenés entidad Deposito

        return new MeDTO(
                user.getId(),
                user.getEmail(),
                user.getRoles(),
                transportistaId,
                clienteId,
                depositoId,
                resolverTipoPortal(user)
        );
    }
    private String resolverTipoPortal(UserAccount user) {

        if (user.getRoles().contains(Role.ADMIN)) {
            return "ADMIN";
        }

        if (tieneAlgunRol(user, Role.TRANSPORTISTA, Role.OPERADOR, Role.CHOFER)) {
            return "TRANSPORTISTA";
        }

        if (user.getRoles().contains(Role.CLIENTE)) {
            return "CLIENTE";
        }

        if (user.getRoles().contains(Role.DEPOSITO)) {
            return "DEPOSITO";
        }

        return "SIN_ROL";
    }

    private boolean tieneAlgunRol(UserAccount user, Role... roles) {
        for (Role role : roles) {
            if (user.getRoles().contains(role)) {
                return true;
            }
        }
        return false;
    }
}
