package ar.com.logisticasoft.dto;

import ar.com.logisticasoft.entity.Role;

import java.util.Set;

public record MeDTO(
        Long userId,
        String email,
        Set<Role> roles,
        Long transportistaId,
        Long clienteId,
        Long depositoId,
        String tipoPortal
) {}
