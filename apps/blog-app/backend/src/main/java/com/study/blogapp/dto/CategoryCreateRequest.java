package com.study.blogapp.dto;

import jakarta.validation.constraints.NotBlank;

// 카테고리 생성 요청 DTO (이름만 받음)
public record CategoryCreateRequest(
        @NotBlank(message = "카테고리 이름은 빈 값일 수 없습니다.")
        String name
) {}
