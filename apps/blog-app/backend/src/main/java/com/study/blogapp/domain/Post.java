package com.study.blogapp.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

// 글 엔티티
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    // 썸네일 이미지 URL (업로드 후 받은 경로, 없을 수 있음)
    private String thumbnailUrl;

    // 글 N : 카테고리 1
    // 문제: @▢▢▢(4)(fetch = ▢▢▢(5))  → (4) 다대일 관계 / (5) 지연 로딩 타입
    @ManyToOne(fetch = FetchType.LAZY)   // (4) ManyToOne / (5) FetchType.LAZY
    @JoinColumn(name = "category_id")
    private Category category;

    // 글 N : 작성자(User) 1 — 누가 쓴 글인지
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    // 글 N : 태그 N
    // 문제: @▢▢▢(6)  → 다대다 관계 어노테이션
    @ManyToMany   // (6) ManyToMany
    @JoinTable(
            name = "post_tags",
            // 문제: (7) 이 테이블(Post) 쪽 FK 컬럼명 / (8) 반대편(Tag) 쪽 FK 컬럼명
            joinColumns = @JoinColumn(name = "post_id"),        // (7) post_id
            inverseJoinColumns = @JoinColumn(name = "tag_id")   // (8) tag_id
    )
    private Set<Tag> tags = new HashSet<>();

    // 조회수 (글 상세 볼 때마다 +1)
    @Column(nullable = false)
    private int viewCount = 0;

    // 좋아요/댓글 수: 비정규화(denormalize) — 매번 COUNT 쿼리 대신 미리 저장해 빠르게 읽음
    //  대신 좋아요/댓글이 추가·삭제될 때마다 같이 갱신해줘야 함 (정합성 책임)
    @Column(nullable = false)
    private int likeCount = 0;

    @Column(nullable = false)
    private int commentCount = 0;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 생성자: 글 작성 시 작성자(author)까지 함께 받음
    public Post(String title, String content, Category category, User author, String thumbnailUrl) {
        this.title = title;
        this.content = content;
        this.category = category;
        this.author = author;
        this.thumbnailUrl = thumbnailUrl;
    }

    // 이 글의 작성자가 주어진 이메일의 사용자인지 확인 (권한 체크용)
    public boolean isAuthor(String email) {
        return this.author != null && this.author.getEmail().equals(email);
    }

    // 저장 직전 자동 호출 → 생성/수정 시각 채움
    // 문제: @▢▢▢(9)  → persist 직전 콜백 어노테이션
    @PrePersist   // (9) PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // 수정 직전 자동 호출
    // 문제: @▢▢▢(10)  → update 직전 콜백 어노테이션
    @PreUpdate   // (10) PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── 도메인 메서드: setter 대신 "의미 있는 행위"로 상태 변경 ──

    // 글 내용 수정
    public void update(String title, String content, Category category, String thumbnailUrl) {
        this.title = title;
        this.content = content;
        this.category = category;
        this.thumbnailUrl = thumbnailUrl;
    }

    // 태그 전체 교체 (기존 비우고 새로 채움)
    public void replaceTags(Set<Tag> newTags) {
        this.tags.clear();
        this.tags.addAll(newTags);
    }

    // 조회수 증가
    public void increaseView() {
        this.viewCount++;
    }

    // 좋아요/댓글 카운터 (음수 방지)
    public void increaseLike()    { this.likeCount++; }
    public void decreaseLike()    { if (this.likeCount > 0) this.likeCount--; }
    public void increaseComment() { this.commentCount++; }
    public void decreaseComment() { if (this.commentCount > 0) this.commentCount--; }
}
