package com.study.blogapp.dto;

// 로그인 성공 응답 DTO
//  tokenType "Bearer" → 클라이언트가 "Authorization: Bearer <token>"으로 쓰라는 힌트
public record TokenResponse(String tokenType, String accessToken) {

    public static TokenResponse of(String accessToken) {
        return new TokenResponse("Bearer", accessToken);
    }
}
