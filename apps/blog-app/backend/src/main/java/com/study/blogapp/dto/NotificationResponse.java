package com.study.blogapp.dto;

import com.study.blogapp.domain.Notification;

import java.time.LocalDateTime;

// 알림 응답 DTO (메시지 문구는 프론트가 type으로 조립)
public record NotificationResponse(
        Long id,
        String type,           // COMMENT | LIKE
        String actorNickname,
        Long postId,
        boolean read,
        LocalDateTime createdAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(), n.getType().name(), n.getActorNickname(),
                n.getPostId(), n.isRead(), n.getCreatedAt());
    }
}
