package com.study.blogapp.dto;

import jakarta.validation.constraints.NotBlank;

// 태그 생성 요청 DTO
public record TagCreateRequest(
        @NotBlank(message = "태그 이름은 빈 값일 수 없습니다.")
        String name
) {}
