package com.study.blogapp.controller;

import com.study.blogapp.dto.LoginRequest;
import com.study.blogapp.dto.PasswordChangeRequest;
import com.study.blogapp.dto.ProfileUpdateRequest;
import com.study.blogapp.dto.SignupRequest;
import com.study.blogapp.dto.TokenResponse;
import com.study.blogapp.dto.UserResponse;
import com.study.blogapp.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// 인증 API (회원가입/로그인) — SecurityConfig에서 /api/auth/** 는 공개 처리됨
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // 회원가입: POST /api/auth/signup → 201
    @PostMapping("/signup")
    public ResponseEntity<UserResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
    }

    // 로그인: POST /api/auth/login → 200 + 토큰
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // 내 정보: GET /api/auth/me → 200 (인증 필요)
    //  Authentication.getName() = JwtAuthenticationFilter가 심어둔 로그인 이메일
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        return ResponseEntity.ok(authService.getMe(authentication.getName()));
    }

    // 닉네임 변경: PATCH /api/auth/me → 200 (인증 필요)
    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(
            @Valid @RequestBody ProfileUpdateRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(authService.updateProfile(authentication.getName(), request));
    }

    // 비밀번호 변경: PUT /api/auth/me/password → 204 (인증 필요)
    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody PasswordChangeRequest request,
            Authentication authentication
    ) {
        authService.changePassword(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }
}
