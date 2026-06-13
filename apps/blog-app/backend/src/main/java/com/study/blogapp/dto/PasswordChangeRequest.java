package com.study.blogapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 비밀번호 변경 요청 DTO
//  보안: 현재 비밀번호를 함께 받아 "본인 확인" 후에만 변경 허용
public record PasswordChangeRequest(
        @NotBlank(message = "현재 비밀번호를 입력하세요.")
        String currentPassword,

        @NotBlank(message = "새 비밀번호를 입력하세요.")
        @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
        String newPassword
) {}
