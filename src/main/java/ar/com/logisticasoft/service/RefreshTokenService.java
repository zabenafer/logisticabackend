package ar.com.logisticasoft.service;

import ar.com.logisticasoft.entity.UserAccount;

public interface RefreshTokenService {
	
	  /** Emite un refresh nuevo y lo guarda en BD (hash). */
	  String issue(UserAccount user, String userAgent, String ip);
	
	  /** Rota el refresh: invalida el anterior y devuelve (user, newRefresh). */
	  RotateResult rotate(String oldRefresh, String userAgent, String ip);
	
	  /** Revoca el refresh recibido (logout). */
	  void revoke(String refresh);
	
	  /** Resultado de la rotación. */
	  record RotateResult(UserAccount user, String newRefreshToken) {}

}
