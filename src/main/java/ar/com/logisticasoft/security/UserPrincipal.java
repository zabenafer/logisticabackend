package ar.com.logisticasoft.security;

import java.util.Set;

import ar.com.logisticasoft.entity.Role;

public record UserPrincipal(
        Long userId,
        String username,
        Long transportistaId,
        Long clienteId,
        Set<Role> roles
) {}