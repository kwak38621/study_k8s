package com.study.blogapp.dto;

import com.study.blogapp.domain.Post;
import com.study.blogapp.domain.Tag;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

// 글 조회 응답 DTO (서버 → 클라이언트)
// Entity(Post)를 그대로 노출하지 않고, 필요한 값만 골라 내보낸다.
public record PostResponse(
        Long id,
        String title,
        String content,
        String thumbnailUrl,    // 썸네일 이미지 URL (없으면 null)
        String categoryName,    // Category 객체 전체가 아니라 이름만
        Long authorId,          // 작성자 식별자 (프론트에서 "내 글인지" 비교용)
        String authorNickname,  // 작성자 닉네임 (User 객체 전체 X)
        Set<String> tagNames,   // Tag 객체들에서 이름만 추출
        int viewCount,          // 조회수
        int likeCount,          // 좋아요 수 (비정규화 값)
        int commentCount,       // 댓글 수 (비정규화 값)
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    // 정적 팩토리 메서드: Post 엔티티 → PostResponse 변환
    // 이런 변환 로직을 DTO 안에 모아두면 Service 코드가 깔끔해진다.
    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getThumbnailUrl(),
                // (1) 카테고리 객체에서 이름만 꺼냄
                post.getCategory().getName(),
                // 작성자 id·닉네임 (작성자가 없는 기존 데이터 대비 null 체크)
                post.getAuthor() != null ? post.getAuthor().getId() : null,
                post.getAuthor() != null ? post.getAuthor().getNickname() : null,
                // (2) Tag Set → 각 Tag의 name만 추출해서 Set으로 모음
                post.getTags().stream()
                        .map(Tag::getName)
                        .collect(Collectors.toSet()),
                post.getViewCount(),
                post.getLikeCount(),
                post.getCommentCount(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
