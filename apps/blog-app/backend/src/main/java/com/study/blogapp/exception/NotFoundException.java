package com.study.blogapp.exception;

// 리소스를 찾을 수 없을 때 던지는 전용 예외 → 전역 핸들러에서 404로 매핑
// RuntimeException 상속 → 호출부에서 try-catch 강제하지 않음(unchecked)
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
