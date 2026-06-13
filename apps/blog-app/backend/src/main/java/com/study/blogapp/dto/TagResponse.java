package com.study.blogapp.dto;

import com.study.blogapp.domain.Tag;

// 태그 조회 응답 DTO
public record TagResponse(Long id, String name) {

    public static TagResponse from(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName());
    }
}
