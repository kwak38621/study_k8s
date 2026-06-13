package com.study.blogapp.dto;

import jakarta.validation.constraints.NotBlank;

// 프로필(닉네임) 수정 요청 DTO
public record ProfileUpdateRequest(
        @NotBlank(message = "닉네임은 빈 값일 수 없습니다.")
        String nickname
) {}
