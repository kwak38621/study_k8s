package com.study.blogapp.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.study.blogapp.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

// ─────────────────────────────────────────────────────────────
// JwtAuthenticationEntryPoint — "인증 안 된 요청"을 가로채 401 + JSON 응답
//
//  보호된 URL에 토큰 없이/잘못된 토큰으로 접근하면 Spring Security가
//  이 클래스의 commence()를 호출 → 우리가 직접 401 JSON을 써준다.
//  (이게 없으면 기본값인 403 + 빈 본문이 나감)
// ─────────────────────────────────────────────────────────────
@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    // Spring Boot가 자동 등록한 JSON 변환기 (객체 → JSON 문자열)
    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());   // 401
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        // 우리 표준 에러 형식으로 응답 본문 작성
        ErrorResponse body = ErrorResponse.of("UNAUTHORIZED", "인증이 필요합니다.");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
