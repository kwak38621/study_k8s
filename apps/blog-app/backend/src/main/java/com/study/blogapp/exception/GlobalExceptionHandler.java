package com.study.blogapp.exception;

import com.study.blogapp.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

// ─────────────────────────────────────────────────────────────
// GlobalExceptionHandler — "모든 컨트롤러의 예외를 한곳에서 처리"
//
//  역할: 각 Controller에서 try-catch 떡칠하지 않고, 예외 종류별로
//        여기서 모아 적절한 HTTP 상태코드 + 표준 에러 응답으로 변환.
//
//  @RestControllerAdvice → 전역 예외 처리기 (모든 @RestController에 적용)
//  @ExceptionHandler(X)  → X 예외가 발생하면 이 메서드가 처리
// ─────────────────────────────────────────────────────────────
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404: 리소스 없음 (글/카테고리 못 찾음)
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of("NOT_FOUND", e.getMessage()));
    }

    // 401: 인증 실패 (로그인 정보 불일치)
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException e) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("UNAUTHORIZED", e.getMessage()));
    }

    // 403: 권한 없음 (남의 글 수정/삭제 등)
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponse> handleForbidden(ForbiddenException e) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.of("FORBIDDEN", e.getMessage()));
    }

    // 409: 중복 (이미 존재하는 이름 등)
    @ExceptionHandler(DuplicateException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of("DUPLICATE", e.getMessage()));
    }

    // 400: 검증 실패 (@Valid 통과 못 함) → 어느 필드가 왜 틀렸는지 모아서 반환
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> fieldErrors = new HashMap<>();
        // 검증 실패한 필드명 → 메시지 매핑
        e.getBindingResult().getFieldErrors()
                .forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("VALIDATION_FAILED", "입력값 검증에 실패했습니다.", fieldErrors));
    }

    // 500: 위에서 안 잡힌 그 외 모든 예외 (예상 못한 서버 오류)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleEtc(Exception e) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("INTERNAL_ERROR", "서버 내부 오류가 발생했습니다."));
    }
}
