package com.study.blogapp.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

// 페이지네이션 응답 래퍼
//  Spring Data의 Page를 그대로 노출하지 않고, 프론트가 쓰기 쉬운 형태로 정리
public record PageResponse<T>(
        List<T> content,       // 현재 페이지 항목들
        int page,              // 현재 페이지 번호 (0부터)
        int size,              // 페이지 크기
        long totalElements,    // 전체 개수
        int totalPages,        // 전체 페이지 수
        boolean first,
        boolean last
) {
    // Page<E> → PageResponse<T> 변환 (mapper로 엔티티를 DTO로)
    public static <E, T> PageResponse<T> of(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
