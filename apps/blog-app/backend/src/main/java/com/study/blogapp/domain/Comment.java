package com.study.blogapp.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 댓글 엔티티 (comments 테이블)
//  글(Post) 1 : 댓글 N  /  작성자(User) 1 : 댓글 N
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // 어떤 글의 댓글인지 (댓글 N : 글 1)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    // 누가 쓴 댓글인지 (댓글 N : 작성자 1)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    // 부모 댓글 (self 참조). null이면 최상위 댓글, 값이 있으면 답글 (1단계만)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Comment parent;

    private LocalDateTime createdAt;

    // 일반 댓글 생성
    public Comment(String content, Post post, User author) {
        this.content = content;
        this.post = post;
        this.author = author;
    }

    // 답글 생성 (부모 지정)
    public Comment(String content, Post post, User author, Comment parent) {
        this.content = content;
        this.post = post;
        this.author = author;
        this.parent = parent;
    }

    // 최상위 댓글인지 (부모 없음)
    public boolean isRoot() {
        return this.parent == null;
    }

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // 작성자 본인 확인 (삭제 권한 체크용)
    public boolean isAuthor(String email) {
        return this.author != null && this.author.getEmail().equals(email);
    }
}
