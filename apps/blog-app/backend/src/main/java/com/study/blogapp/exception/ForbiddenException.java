package com.study.blogapp.exception;

// 인증은 됐지만 권한이 없을 때 (남의 글 수정/삭제 시도 등) → 전역 핸들러에서 403으로 매핑
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
