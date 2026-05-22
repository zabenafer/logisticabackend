package ar.com.logisticasoft.service.impl;

import java.util.stream.Collectors;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ar.com.logisticasoft.repository.UserAccountRepository;
import ar.com.logisticasoft.security.jwt.JwtService;
import ar.com.logisticasoft.service.AuthService;
import ar.com.logisticasoft.web.auth.LoginResponse;

@Service
public class AuthServiceImpl implements AuthService {
	
	 private final UserAccountRepository userRepo;
	 private final PasswordEncoder passwordEncoder;
	 private final JwtService jwtService;
	
	 public AuthServiceImpl(UserAccountRepository userRepo, PasswordEncoder passwordEncoder, JwtService jwtService) {
	   this.userRepo = userRepo;
	   this.passwordEncoder = passwordEncoder;
	   this.jwtService = jwtService;
	 }
	  
	 @Override
	 public AuthResult login(String usernameOrEmail, String password) {
	   var user = userRepo.findByUsernameOrEmail(usernameOrEmail)
	       .orElseThrow(() -> new BadCredentialsException("Usuario o contraseña inválidos"));

	   if (!user.isEnabled()) throw new DisabledException("Usuario deshabilitado");

	   if (!passwordEncoder.matches(password, user.getPasswordHash()))
	     throw new BadCredentialsException("Usuario o contraseña inválidos");

	   String accessToken = jwtService.generateAccessToken(user);

		 Long transportistaId = user.getTransportista() != null
				 ? user.getTransportista().getId()
				 : null;

	    var body = new LoginResponse(
	            accessToken,
				transportistaId,
	            user.getUsername(),
	            user.getRoles().stream().map(Enum::name).collect(Collectors.toList())
        );
        return new AuthResult(user, body);
      }
}
