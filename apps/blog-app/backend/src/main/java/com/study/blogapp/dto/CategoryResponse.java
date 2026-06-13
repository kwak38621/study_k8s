package com.study.blogapp.dto;

import com.study.blogapp.domain.Category;

// 카테고리 조회 응답 DTO
//  postCount: 사이드바에 "개발 28" 처럼 카테고리별 글 개수 표시용
public record CategoryResponse(Long id, String name, long postCount) {

    // Entity → DTO 변환 (개수 포함)
    public static CategoryResponse of(Category category, long postCount) {
        return new CategoryResponse(category.getId(), category.getName(), postCount);
    }
}
