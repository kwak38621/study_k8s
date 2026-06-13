package com.study.blogapp.exception;

// 이미 존재하는 값을 또 만들려 할 때 (이름 중복 등) → 전역 핸들러에서 409로 매핑
public class DuplicateException extends RuntimeException {

    public DuplicateException(String message) {
        super(message);
    }
}
