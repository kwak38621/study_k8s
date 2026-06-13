package com.study.blogapp.config;

import com.study.blogapp.security.JwtAuthenticationEntryPoint;
import com.study.blogapp.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// ─────────────────────────────────────────────────────────────
// SecurityConfig — Spring Security 설정의 중심
//
//  정하는 것:
//   1) 어떤 URL은 공개(permitAll), 어떤 URL은 인증 필요(authenticated)
//   2) JWT 방식이므로 세션 안 씀(STATELESS), CSRF 끔
//   3) 우리가 만든 JwtAuthenticationFilter를 필터 체인에 등록
//   4) 비밀번호 암호화기(BCrypt) 빈 등록
//
//  @EnableWebSecurity → Spring Security 활성화
// ─────────────────────────────────────────────────────────────
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    // 보안 필터 체인: "요청을 어떻게 검문할지"의 규칙표
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CORS: 다른 출처(프론트 localhost:5173)의 요청 허용 (아래 corsConfigurationSource 빈 사용)
                .cors(cors -> {})
                // CSRF: 쿠키 기반 공격 방어 기능. JWT(헤더 토큰)는 쿠키를 안 쓰니 끔
                .csrf(csrf -> csrf.disable())
                // 세션 안 씀 → 매 요청을 토큰으로만 인증 (무상태)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 인증 안 된 요청 → 401 + JSON (기본 403 빈 본문 대신)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
                // URL별 접근 권한
                .authorizeHttpRequests(auth -> auth
                        // 회원가입/로그인만 공개 (/api/auth/me 는 인증 필요)
                        .requestMatchers("/api/auth/signup", "/api/auth/login").permitAll()
                        // "내 글"은 GET이어도 인증 필요 (아래 공개 규칙보다 먼저 와야 함)
                        .requestMatchers(HttpMethod.GET, "/api/posts/mine").authenticated()
                        // 글/카테고리/태그 "조회(GET)"는 공개
                        .requestMatchers(HttpMethod.GET, "/api/posts/**", "/api/categories/**", "/api/tags/**").permitAll()
                        // 업로드된 이미지 정적 파일은 공개
                        .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()
                        // 그 외(글 작성/수정/삭제 등)는 인증 필요
                        .anyRequest().authenticated()
                )
                // 기본 username/password 폼 로그인 필터보다 앞에 우리 JWT 필터를 끼움
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 비밀번호 암호화기: 회원가입 시 해싱 저장, 로그인 시 비교에 사용
    //  BCrypt = 같은 비번도 매번 다른 해시 생성(솔트 포함) → 안전
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // CORS 설정: React 개발 서버(5173)에서 오는 요청을 허용
    //  브라우저는 다른 출처(포트 다름) 요청을 기본 차단 → 서버가 "허용한다"고 응답해야 통과
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));   // 허용할 프론트 주소
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));   // 모든 헤더 허용 (Authorization 포함)
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);   // 모든 경로에 적용
        return source;
    }
}
