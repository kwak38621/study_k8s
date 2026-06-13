package com.study.blogapp.dto;

import com.study.blogapp.domain.Comment;

import java.time.LocalDateTime;
import java.util.List;

// 댓글 조회 응답 DTO
//  replies: 이 댓글에 달린 답글들 (최상위 댓글만 채워지고, 답글의 replies는 빈 리스트)
public record CommentResponse(
        Long id,
        String content,
        Long authorId,
        String authorNickname,
        LocalDateTime createdAt,
        List<CommentResponse> replies
) {
    // 답글 / 단일 댓글 (자식 없음)
    public static CommentResponse leaf(Comment c) {
        return new CommentResponse(c.getId(), c.getContent(),
                c.getAuthor().getId(), c.getAuthor().getNickname(), c.getCreatedAt(), List.of());
    }

    // 최상위 댓글 + 답글 목록
    public static CommentResponse withReplies(Comment c, List<CommentResponse> replies) {
        return new CommentResponse(c.getId(), c.getContent(),
                c.getAuthor().getId(), c.getAuthor().getNickname(), c.getCreatedAt(), replies);
    }
}
