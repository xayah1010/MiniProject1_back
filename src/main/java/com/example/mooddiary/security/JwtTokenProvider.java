package com.example.mooddiary.security;

import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

  @Value("${app.jwt-secret}")
  private String jwtSecret;

  // 개발용 2시간
  private final long validityMs = 1000L * 60 * 60 * 2;

  public String createToken(Long userId, String email) {
    Date now = new Date();
    Date exp = new Date(now.getTime() + validityMs);

    byte[] key = jwtSecret.getBytes(StandardCharsets.UTF_8); // ★ 평문 시크릿을 바이트로

    return Jwts.builder()
        .setSubject(String.valueOf(userId))
        .claim("email", email)
        .setIssuedAt(now)
        .setExpiration(exp)
        .signWith(SignatureAlgorithm.HS256, key) // ★ String 오버로드(=Base64 기대) 금지
        .compact();
  }

  public Jws<Claims> parseClaims(String token) {
    byte[] key = jwtSecret.getBytes(StandardCharsets.UTF_8); // ★ 검증도 동일 키 타입
    return Jwts.parser()
        .setSigningKey(key)                 // ★ String 오버로드 금지
        .setAllowedClockSkewSeconds(60)
        .parseClaimsJws(token);
  }

  public Long getUserId(String token) {
    return Long.valueOf(parseClaims(token).getBody().getSubject());
  }

  public boolean validate(String token) {
    try {
      parseClaims(token);
      return true;
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }
}
