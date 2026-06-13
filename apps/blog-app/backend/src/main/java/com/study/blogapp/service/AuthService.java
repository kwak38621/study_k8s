package com.study.blogapp.service;

import com.study.blogapp.domain.User;
import com.study.blogapp.dto.LoginRequest;
import com.study.blogapp.dto.PasswordChangeRequest;
import com.study.blogapp.dto.ProfileUpdateRequest;
import com.study.blogapp.dto.SignupRequest;
import com.study.blogapp.dto.TokenResponse;
import com.study.blogapp.dto.UserResponse;
import com.study.blogapp.exception.DuplicateException;
import com.study.blogapp.exception.UnauthorizedException;
import com.study.blogapp.repository.UserRepository;
import com.study.blogapp.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ─────────────────────────────────────────────────────────────
// AuthService — 회원가입 / 로그인 비즈니스 로직
//
//  주입받는 것:
//   - UserRepository    : 회원 DB 접근
//   - PasswordEncoder   : 비밀번호 암호화/비교 (SecurityConfig의 BCrypt 빈)
//   - JwtTokenProvider  : 로그인 성공 시 토큰 발급
// ─────────────────────────────────────────────────────────────
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    // ── 회원가입 ──
    public UserResponse signup(SignupRequest req) {
        // 1) 이메일 중복 체크
        if (userRepository.existsByEmail(req.email())) {
            throw new DuplicateException("이미 가입된 이메일입니다: " + req.email());
        }
        // 2) 비밀번호 암호화 (평문 절대 저장 X)
        String encodedPassword = passwordEncoder.encode(req.password());
        // 3) 저장
        User saved = userRepository.save(new User(req.email(), encodedPassword, req.nickname()));
        // 4) 비밀번호 뺀 정보만 반환
        return UserResponse.from(saved);
    }

    // ── 로그인 ──
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        // 1) 이메일로 회원 조회 (없으면 401 — "어느 쪽이 틀렸는지" 노출 안 함이 보안상 좋음)
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new UnauthorizedException("이메일 또는 비밀번호가 올바르지 않습니다."));
        // 2) 비밀번호 비교 (입력 평문 vs DB의 BCrypt 해시)
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new UnauthorizedException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }
        // 3) 토큰 발급해서 반환
        String token = tokenProvider.generateToken(user.getEmail(), user.getRole());
        return TokenResponse.of(token);
    }

    // ── 내 정보 조회 ──
    // 로그인된 사용자의 정보 (프론트에서 "내가 누구인지" 파악 → 권한 UI 제어용)
    @Transactional(readOnly = true)
    public UserResponse getMe(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("인증 정보가 올바르지 않습니다."));
        return UserResponse.from(user);
    }

    // ── 닉네임 변경 ──
    public UserResponse updateProfile(String email, ProfileUpdateRequest req) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("인증 정보가 올바르지 않습니다."));
        user.changeNickname(req.nickname());   // 더티 체킹으로 자동 UPDATE
        return UserResponse.from(user);
    }

    // ── 비밀번호 변경 ──
    public void changePassword(String email, PasswordChangeRequest req) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("인증 정보가 올바르지 않습니다."));
        // 현재 비밀번호 확인 (틀리면 401)
        if (!passwordEncoder.matches(req.currentPassword(), user.getPassword())) {
            throw new UnauthorizedException("현재 비밀번호가 올바르지 않습니다.");
        }
        // 새 비밀번호 암호화해서 저장
        user.changePassword(passwordEncoder.encode(req.newPassword()));
    }
}
