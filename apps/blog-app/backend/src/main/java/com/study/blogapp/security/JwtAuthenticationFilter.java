package com.study.blogapp.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// ─────────────────────────────────────────────────────────────
// JwtAuthenticationFilter — 매 요청마다 한 번씩 실행되는 인증 필터
//
//  흐름: 요청 도착 → Authorization 헤더에서 토큰 추출 → 검증 →
//        유효하면 "이 요청은 누가 보냈다"를 SecurityContext에 기록 → 다음 단계로
//
//  OncePerRequestFilter: 한 요청당 정확히 한 번만 실행되도록 보장하는 베이스 클래스
// ─────────────────────────────────────────────────────────────
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1) 헤더에서 토큰 꺼내기
        String token = resolveToken(request);

        // 2) 토큰이 있고 유효하면 → 인증 정보를 SecurityContext에 심는다
        if (token != null && tokenProvider.validate(token)) {
            String email = tokenProvider.getEmail(token);
            String role = tokenProvider.getRole(token);

            // 권한 객체 생성 (Spring Security는 "ROLE_" 접두사 관례를 씀)
            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));

            // 인증 토큰 생성 (principal = email). 비밀번호는 이미 검증됐으니 null
            var authentication = new UsernamePasswordAuthenticationToken(email, null, authorities);

            // "현재 요청은 이 사용자가 인증된 상태" 라고 등록
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        // 토큰이 없거나 무효면 인증 안 심음 → 보호된 URL이면 뒤에서 401 처리됨

        // 3) 다음 필터/컨트롤러로 진행
        filterChain.doFilter(request, response);
    }

    // "Authorization: Bearer <토큰>" 헤더에서 토큰 부분만 추출
    private String resolveToken(HttpServletRequest request) {
        String bearer = request.getHeader("Authorization");
        if (bearer != null && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);   // "Bearer " 7글자 뒤가 실제 토큰
        }
        return null;
    }
}
