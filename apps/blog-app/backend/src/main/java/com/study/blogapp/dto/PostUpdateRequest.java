package com.study.blogapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

// 글 수정 요청 DTO (클라이언트 → 서버)
// Create와 거의 같지만, 의미상 분리해두는 게 정석 (나중에 요구사항이 달라질 수 있음)
public record PostUpdateRequest(

        // 문제: 아래 3개도 PostCreateRequest와 동일한 검증 어노테이션을 붙여보기
        @NotBlank(message = "제목은 빈 값일 수 없습니다.")   // (4) NotBlank
        String title,

        @NotBlank(message = "본문은 빈 값일 수 없습니다.")   // (5) NotBlank
        String content,

        @NotNull(message = "카테고리 ID는 null일 수 없습니다.")   // (6) NotNull
        Long categoryId,

        Set<String> tagNames,

        // 썸네일 이미지 URL (선택)
        String thumbnailUrl

) {}
