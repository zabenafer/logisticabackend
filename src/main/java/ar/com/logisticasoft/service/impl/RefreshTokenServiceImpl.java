// src/main/java/ar/com/logisticasoft/service/impl/RefreshTokenServiceImpl.java
package ar.com.logisticasoft.service.impl;

import java.time.*;
import java.util.*;

import org.springframework.beans.factory.annotation.Value;        // <- importa esto
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.com.logisticasoft.entity.RefreshToken;
import ar.com.logisticasoft.entity.UserAccount;
import ar.com.logisticasoft.repository.RefreshTokenRepository;
import ar.com.logisticasoft.security.TokenHash;
import ar.com.logisticasoft.security.jwt.JwtService;
import ar.com.logisticasoft.service.RefreshTokenService;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

  private final RefreshTokenRepository repo;
  private final JwtService jwt;

  // ⬇️ valores leídos de application.properties
  @Value("${app.session.max-idle-minutes:2}")
  private long maxIdleMinutes;

  @Value("${app.session.max-absolute-hours:0}")
  private long maxAbsoluteHours;

  public RefreshTokenServiceImpl(RefreshTokenRepository repo, JwtService jwt) {
    this.repo = repo; this.jwt = jwt;
  }

  @Override
  @Transactional
  public String issue(UserAccount user, String userAgent, String ip) {
    String refresh = jwt.generateRefreshToken(user);
    String jti = jwt.getJti(refresh);

    Instant now = Instant.now();

    RefreshToken rt = new RefreshToken();
    rt.setJti(jti);
    rt.setTokenHash(TokenHash.sha256(refresh));
    rt.setUser(user);
    rt.setIssuedAt(now);                                                   // <- última actividad
    rt.setExpiresAt(now.plus(Duration.ofDays(jwt.getRefreshDays())));
    rt.setFamilyId(UUID.randomUUID().toString());
    rt.setUserAgent(userAgent);
    rt.setIp(ip);
    repo.save(rt);

    return refresh;
  }

  @Override
  @Transactional
  public RotateResult rotate(String oldRefresh, String userAgent, String ip) {
    if (!jwt.isValid(oldRefresh) || !jwt.isRefresh(oldRefresh)) {
      throw new BadCredentialsException("Refresh inválido");
    }

    String jti = jwt.getJti(oldRefresh);
    RefreshToken db = repo.findByJti(jti)
        .orElseThrow(() -> new BadCredentialsException("Refresh desconocido"));

    Instant now = Instant.now();

    // ⛔ INACTIVIDAD: tiempo desde la ÚLTIMA rotación/login
    long idleMin = Duration.between(db.getIssuedAt(), now).toMinutes();
    if (idleMin > maxIdleMinutes) {
      db.setRevokedAt(now);
      repo.save(db);
      throw new BadCredentialsException("Sesión expirada por inactividad");
    }

    // (Opcional) TOPE ABSOLUTO de sesión por familia
    if (maxAbsoluteHours > 0) {
      // necesitás el método findFirstByFamilyIdOrderByIssuedAtAsc en el repo (ver abajo)
      var first = repo.findFirstByFamilyIdOrderByIssuedAtAsc(db.getFamilyId()).orElse(db);
      boolean expiredAbs = first.getIssuedAt()
          .plus(Duration.ofHours(maxAbsoluteHours))
          .isBefore(now);
      if (expiredAbs) {
        db.setRevokedAt(now);
        repo.save(db);
        throw new BadCredentialsException("Sesión expirada (tope absoluto)");
      }
    }

    if (db.getRevokedAt() != null || db.getExpiresAt().isBefore(now)) {
      throw new BadCredentialsException("Refresh revocado/expirado");
    }

    // ✅ Rotación normal (usuario activo)
    String newRefresh = jwt.generateRefreshToken(db.getUser());
    String newJti = jwt.getJti(newRefresh);

    db.setRevokedAt(now);
    db.setReplacedByJti(newJti);
    repo.save(db);

    RefreshToken rt = new RefreshToken();
    rt.setJti(newJti);
    rt.setTokenHash(TokenHash.sha256(newRefresh));
    rt.setUser(db.getUser());
    rt.setIssuedAt(now);                                                   // <- registra actividad
    rt.setExpiresAt(now.plus(Duration.ofDays(jwt.getRefreshDays())));
    rt.setFamilyId(db.getFamilyId());
    rt.setUserAgent(userAgent);
    rt.setIp(ip);
    repo.save(rt);

    return new RotateResult(db.getUser(), newRefresh);
  }

  @Override
  @Transactional
  public void revoke(String refresh) {
    if (!jwt.isValid(refresh) || !jwt.isRefresh(refresh)) return;
    String jti = jwt.getJti(refresh);
    repo.findByJti(jti).ifPresent(rt -> {
      rt.setRevokedAt(Instant.now());
      repo.save(rt);
    });
  }
}
