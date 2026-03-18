package ar.com.logisticasoft.service;

import ar.com.logisticasoft.entity.UserAccount;
import ar.com.logisticasoft.web.auth.LoginResponse;

public interface AuthService {
	  AuthResult login(String usernameOrEmail, String password);
	  record AuthResult(UserAccount user, LoginResponse body) {}
}
