package com.study.blogapp.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 알림 엔티티 (notifications 테이블)
//  recipient(받는 사람)에게, actor(행동한 사람)가 post에 type(댓글/좋아요) 했다는 알림
//  actorNickname/postId 는 비정규화 — 알림 표시에 필요한 값만 들고 있어 조회가 가볍다
@Entity
@Table(name = "notifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 알림 받는 사람 (글 작성자)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    // 행동한 사람 닉네임 + 관련 글 id (표시·링크용)
    private String actorNickname;
    private Long postId;

    // 읽음 여부 (컬럼명은 예약어 회피 위해 is_read)
    @Column(name = "is_read", nullable = false)
    private boolean read = false;

    private LocalDateTime createdAt;

    public Notification(User recipient, NotificationType type, String actorNickname, Long postId) {
        this.recipient = recipient;
        this.type = type;
        this.actorNickname = actorNickname;
        this.postId = postId;
    }

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // 읽음 처리
    public void markRead() {
        this.read = true;
    }
}
