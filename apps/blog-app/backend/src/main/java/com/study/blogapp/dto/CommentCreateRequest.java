package com.study.blogapp.dto;

import jakarta.validation.constraints.NotBlank;

// 댓글 작성 요청 DTO
//  parentId: 답글이면 부모 댓글 id, 일반 댓글이면 null
public record CommentCreateRequest(
        @NotBlank(message = "댓글 내용은 빈 값일 수 없습니다.")
        String content,
        Long parentId
) {}
