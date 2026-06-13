package com.study.blogapp.exception;

// 인증 실패(로그인 정보 불일치 등) → 전역 핸들러에서 401로 매핑
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
