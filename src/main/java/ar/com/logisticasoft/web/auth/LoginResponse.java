package ar.com.logisticasoft.web.auth;

import java.util.List;

public record LoginResponse(
	    String accessToken,
	    Long transportistaId,
	    String username,
	    List<String> roles
	) {}
