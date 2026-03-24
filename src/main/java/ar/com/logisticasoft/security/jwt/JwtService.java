package ar.com.logisticasoft.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ar.com.logisticasoft.entity.UserAccount;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.*;
import java.util.*;

@Service
public class JwtService {

  @Value("${app.jwt.secret}") private String secret;
  @Value("${app.jwt.access.minutes}") private long accessMinutes;
  @Value("${app.jwt.refresh.days}") private long refreshDays;
  
  public long getRefreshDays() { return refreshDays; }
  
  private Key key() {
    return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public String generateAccessToken(UserAccount user) {
    Instant now = Instant.now();
    Map<String, Object> claims = new HashMap<>();
    claims.put("username", user.getUsername());
    claims.put("email", user.getEmail());
    if (user.getTransportista() != null) {
      claims.put("tid", user.getTransportista().getId());
    }
    claims.put("roles", user.getRoles().stream().map(Enum::name).toList());

    if (user.getTransportista() != null) {
      claims.put("tid", user.getTransportista().getId());
    }

    return Jwts.builder()
        .setSubject(String.valueOf(user.getId()))
        .setIssuedAt(Date.from(now))
        .setExpiration(Date.from(now.plus(Duration.ofMinutes(accessMinutes))))
        .addClaims(claims)
        .signWith(key(), SignatureAlgorithm.HS256)
        .compact();
  }
  
  public String generateRefreshToken(UserAccount user) {
	  Instant now = Instant.now();
	  String jti = UUID.randomUUID().toString();
	  return Jwts.builder()
	      .setSubject(String.valueOf(user.getId()))
	      .setId(jti) // <-- jti
	      .claim("type", "refresh")
	      .setIssuedAt(Date.from(now))
	      .setExpiration(Date.from(now.plus(Duration.ofDays(refreshDays))))
	      .signWith(key(), SignatureAlgorithm.HS256)
	      .compact();
  }

  public boolean isValid(String token) {
    try {
      Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token);
      return true;
    } catch (JwtException e) {
      return false;
    }
  }

  public Long getTransportistaId(String token) {
    Object tid = getClaims(token).get("tid");
    if (tid == null) return null;
    if (tid instanceof Integer i) return i.longValue();
    if (tid instanceof Long l) return l;
    return Long.valueOf(tid.toString());
  }

  public List<String> getRoles(String token) {
    Object r = getClaims(token).get("roles");
    if (r instanceof List<?> list) return list.stream().map(Object::toString).toList();
    return List.of();
  }

  private Claims getClaims(String token) {
    return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token).getBody();
  }

  // === NUEVO ===
  public String getSubject(String token) {
    return getClaims(token).getSubject();
  }

  public String getUsername(String token) {
    return getClaims(token).get("username", String.class);
  }

  public String getEmail(String token) {
    return getClaims(token).get("email", String.class);
  }
  
  public String getJti(String token) {
	  return getClaims(token).getId();
  }

  public boolean isRefresh(String token) {
	  return "refresh".equals(getClaims(token).get("type", String.class));
  }
}
