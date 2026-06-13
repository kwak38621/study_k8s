package com.study.blogapp.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// ─────────────────────────────────────────────────────────────
// User — 회원 엔티티 (users 테이블과 매핑)
//
//  로그인의 핵심 데이터: email(아이디 역할) + password(암호화 저장).
//  ⚠️ password는 절대 평문 저장 X → 회원가입 시 BCrypt로 암호화해서 저장 (다음 단계).
//  ⚠️ User 엔티티를 응답으로 그대로 노출 X → password가 새어나감 → DTO로 변환.
// ─────────────────────────────────────────────────────────────
@Entity
@Table(name = "users")   // 'user'는 일부 DB의 예약어라 'users'로 명시
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 로그인 아이디 역할 (중복 불가)
    @Column(nullable = false, unique = true)
    private String email;

    // 암호화된 비밀번호 (BCrypt 해시가 저장됨)
    @Column(nullable = false)
    private String password;

    // 화면에 표시할 이름
    @Column(nullable = false)
    private String nickname;

    // 권한 등급: enum을 문자열("USER"/"ADMIN")로 DB에 저장
    //   EnumType.STRING → 가독성·안전성 good (ORDINAL은 순서 바뀌면 데이터 깨짐 → 쓰지 마)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private LocalDateTime createdAt;

    // 생성자: 가입 시 필요한 값만 받음 (role은 기본 USER로)
    public User(String email, String password, String nickname) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
        this.role = Role.USER;
    }

    // 저장 직전 가입 시각 자동 기록
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ── 프로필 변경 도메인 메서드 ──

    // 닉네임 변경
    public void changeNickname(String nickname) {
        this.nickname = nickname;
    }

    // 비밀번호 변경 (이미 암호화된 값을 받음 — 암호화는 Service 책임)
    public void changePassword(String encodedPassword) {
        this.password = encodedPassword;
    }
}
