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
	private static final String REFRESH_COOKIE_NAME = "refreshToken";
	private static final String REFRESH_COOKIE_PATH = "/api/auth";
	private static final String LEGACY_REFRESH_COOKIE_PATH = "/api/auth/refresh";

	public AuthController(AuthService authService, RefreshTokenService refreshSvc, JwtService jwt) {
		this.authService = authService;
		this.refreshSvc = refreshSvc;
		this.jwt = jwt;
	}

	private ResponseCookie buildRefreshCookie(String value) {
		return ResponseCookie.from(REFRESH_COOKIE_NAME, value)
				.httpOnly(true)
				.secure(false)                 // 🔒 poner true en PROD (HTTPS)
				.sameSite("Strict")
				.path(REFRESH_COOKIE_PATH)
				.maxAge(Duration.ofDays(jwt.getRefreshDays()))
				.build();
	}

	private ResponseCookie buildClearCookie(String path) {
		return ResponseCookie.from(REFRESH_COOKIE_NAME, "")
				.httpOnly(true)
				.secure(false)                 // 🔒 poner true en PROD (HTTPS)
				.sameSite("Strict")
				.path(path)
				.maxAge(0)
				.build();
	}

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req, HttpServletRequest httpReq) {
		var result = authService.login(req.usernameOrEmail(), req.password());

		String ua = httpReq.getHeader("User-Agent");
		String ip = httpReq.getRemoteAddr();
		String refreshToken = refreshSvc.issue(result.user(), ua, ip);

		ResponseCookie cookie = buildRefreshCookie(refreshToken);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.SET_COOKIE, cookie.toString());
		// Limpia una posible cookie vieja con path legacy
		headers.add(HttpHeaders.SET_COOKIE, buildClearCookie(LEGACY_REFRESH_COOKIE_PATH).toString());

		return ResponseEntity.ok()
				.headers(headers)
				.body(result.body());
	}

	@PostMapping("/refresh")
	public ResponseEntity<Map<String, Object>> refresh(
	  @CookieValue(name = "refreshToken", required = false) String rt,
	  HttpServletRequest req) {

		if (rt == null) throw new BadCredentialsException("Refresh no presente");

		var rotated = refreshSvc.rotate(rt, req.getHeader("User-Agent"), req.getRemoteAddr());
		String newAccess = jwt.generateAccessToken(rotated.user());

		ResponseCookie cookie = buildRefreshCookie(rotated.newRefreshToken());

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.SET_COOKIE, cookie.toString());
		// Limpia una posible cookie vieja con path legacy
		headers.add(HttpHeaders.SET_COOKIE, buildClearCookie(LEGACY_REFRESH_COOKIE_PATH).toString());

		return ResponseEntity.ok()
				.headers(headers)
				.body(Map.of("accessToken", newAccess));
		// ===== FIN CAMBIO NUEVO =====
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(
	  @CookieValue(name = "refreshToken", required = false) String rt) {

		if (rt != null) refreshSvc.revoke(rt);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.SET_COOKIE, buildClearCookie(REFRESH_COOKIE_PATH).toString());
		headers.add(HttpHeaders.SET_COOKIE, buildClearCookie(LEGACY_REFRESH_COOKIE_PATH).toString());

		return ResponseEntity.noContent()
				.headers(headers)
				.build();
		}
}
