package com.study.blogapp.security;

import com.study.blogapp.domain.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

// ─────────────────────────────────────────────────────────────
// JwtTokenProvider — JWT 토큰의 "발급기 + 검증기"
//
//  하는 일 2가지:
//   1) 발급: 로그인 성공 시 email·role을 담은 토큰을 비밀키로 서명해 생성
//   2) 검증: 들어온 토큰의 서명/만료를 확인하고, 안에서 email·role을 꺼냄
//
//  @Component → Spring이 관리하는 빈으로 등록 (다른 곳에서 주입받아 사용)
// ─────────────────────────────────────────────────────────────
@Component
public class JwtTokenProvider {

    private final SecretKey key;      // 서명/검증에 쓰는 비밀키 (서버만 보유)
    private final long validityMs;    // 토큰 유효시간 (밀리초)

    // 생성자에서 application.yml의 jwt 설정을 주입받음
    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms}") long validityMs
    ) {
        // 문자열 비밀키 → HMAC-SHA 키 객체로 변환 (HS256은 최소 32바이트 필요)
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.validityMs = validityMs;
    }

    // ── 1) 토큰 발급 ──
    public String generateToken(String email, Role role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + validityMs);
        return Jwts.builder()
                .subject(email)              // sub: 누구인지 (로그인 이메일)
                .claim("role", role.name())  // 커스텀 클레임: 권한
                .issuedAt(now)               // iat: 발급 시각
                .expiration(expiry)          // exp: 만료 시각
                .signWith(key)               // 비밀키로 서명 (위조 방지)
                .compact();                  // 최종 문자열로 직렬화
    }

    // ── 2) 토큰에서 정보 꺼내기 ──
    public String getEmail(String token) {
        return parse(token).getSubject();
    }

    public String getRole(String token) {
        return parse(token).get("role", String.class);
    }

    // ── 토큰 유효성 검사 (서명 위조·만료·형식 오류면 false) ──
    public boolean validate(String token) {
        try {
            parse(token);   // 파싱이 성공하면 = 서명 OK + 만료 전
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // 서명 불일치, 만료, 형식 오류 등 모두 여기로
            return false;
        }
    }

    // 내부 공통: 토큰을 비밀키로 검증하고 Payload(Claims) 반환
    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)             // 이 비밀키로 서명 검증
                .build()
                .parseSignedClaims(token)    // 서명 확인 + 파싱 (실패 시 예외)
                .getPayload();               // Payload(claims) 꺼냄
    }
}
