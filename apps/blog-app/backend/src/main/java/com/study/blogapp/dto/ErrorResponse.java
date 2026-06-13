package com.study.blogapp.dto;

import java.util.Map;

// 표준 에러 응답 형식 (모든 예외를 이 모양으로 통일해서 클라이언트에 내려줌)
//   code: 에러 식별 코드 / message: 사람이 읽을 메시지 / fieldErrors: 검증 실패 시 필드별 사유
public record ErrorResponse(
        String code,
        String message,
        Map<String, String> fieldErrors
) {
    // 검증 실패가 없는 일반 에러용 간편 생성자
    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message, null);
    }
}
