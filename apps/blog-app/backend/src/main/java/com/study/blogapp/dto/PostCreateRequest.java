package com.study.blogapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

// 글 생성 요청 DTO (클라이언트 → 서버)
// record 로 작성: 불변 데이터 운반체
public record PostCreateRequest(

        // 제목: 빈 값 불가
        // 문제: @▢▢▢(1)  → 문자열이 null/빈문자/공백이면 거부하는 검증 어노테이션
        @NotBlank(message = "제목은 빈 값일 수 없습니다.")   // (1) NotBlank
        String title,

        // 본문: 빈 값 불가
        @NotBlank(message = "본문은 빈 값일 수 없습니다.")   // (2) NotBlank
        String content,

        // 카테고리 id: null 불가 (객체 전체가 아니라 id만 받음)
        // 문제: @▢▢▢(3)  → 값이 null이면 거부하는 검증 어노테이션
        @NotNull(message = "카테고리 ID는 null일 수 없습니다.")   // (3) NotNull
        Long categoryId,

        // 태그 이름 목록 (선택 사항 → 검증 없음)
        Set<String> tagNames,

        // 썸네일 이미지 URL (선택)
        String thumbnailUrl

) {}
