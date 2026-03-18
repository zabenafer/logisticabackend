package ar.com.logisticasoft.controller;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import ar.com.logisticasoft.security.jwt.JwtService;
import ar.com.logisticasoft.service.AuthService;
import ar.com.logisticasoft.service.RefreshTokenService;
import ar.com.logisticasoft.web.auth.LoginRequest;
import ar.com.logisticasoft.web.auth.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	  private final AuthService authService;
	  private final RefreshTokenService refreshSvc;
	  private final JwtService jwt;

	  public AuthController(AuthService authService, RefreshTokenService refreshSvc, JwtService jwt) {
	    this.authService = authService;
	    this.refreshSvc = refreshSvc;
	    this.jwt = jwt;
	  }

	  @PostMapping("/login")
	  public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req, HttpServletRequest httpReq) {
	    var result = authService.login(req.usernameOrEmail(), req.password());

	    String ua = httpReq.getHeader("User-Agent");
	    String ip = httpReq.getRemoteAddr();
	    String refreshToken = refreshSvc.issue(result.user(), ua, ip);

	    ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken)
	        .httpOnly(true)
	        .secure(false)                 // 🔒 poner true en PROD (HTTPS)
	        .sameSite("Strict")
	        .path("/api/auth/refresh")     // la cookie solo viaja a /refresh
	        .maxAge(Duration.ofDays(jwt.getRefreshDays()))
	        .build();

	    return ResponseEntity.ok()
	        .header(HttpHeaders.SET_COOKIE, cookie.toString())
	        .body(result.body());
	  }

	  @PostMapping("/refresh")
	  public ResponseEntity<Map<String, Object>> refresh(
	      @CookieValue(name = "refreshToken", required = false) String rt,
	      HttpServletRequest req) {

	    if (rt == null) throw new BadCredentialsException("Refresh no presente");

	    var rotated = refreshSvc.rotate(rt, req.getHeader("User-Agent"), req.getRemoteAddr());
	    String newAccess = jwt.generateAccessToken(rotated.user());

	    ResponseCookie cookie = ResponseCookie.from("refreshToken", rotated.newRefreshToken())
	        .httpOnly(true)
	        .secure(false)                 // 🔒 true en PROD (HTTPS)
	        .sameSite("Strict")
	        .path("/api/auth/refresh")
	        .maxAge(Duration.ofDays(jwt.getRefreshDays()))
	        .build();

	    return ResponseEntity.ok()
	        .header(HttpHeaders.SET_COOKIE, cookie.toString())
	        .body(Map.of("accessToken", newAccess));
	  }

	  @PostMapping("/logout")
	  public ResponseEntity<Void> logout(
	      @CookieValue(name = "refreshToken", required = false) String rt) {

	    if (rt != null) refreshSvc.revoke(rt);

	    ResponseCookie clear = ResponseCookie.from("refreshToken", "")
	        .httpOnly(true)
	        .secure(false)                 // 🔒 true en PROD (HTTPS)
	        .sameSite("Strict")
	        .path("/api/auth/refresh")
	        .maxAge(0)
	        .build();

	    return ResponseEntity.noContent()
	        .header(HttpHeaders.SET_COOKIE, clear.toString())
	        .build();
	  }
}
