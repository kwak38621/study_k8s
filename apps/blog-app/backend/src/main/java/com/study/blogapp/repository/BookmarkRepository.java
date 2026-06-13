package com.study.blogapp.repository;

import com.study.blogapp.domain.Bookmark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// 북마크 저장소
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    // 토글/상태 확인: 특정 사용자가 특정 글을 북마크했는지
    Optional<Bookmark> findByUser_IdAndPost_Id(Long userId, Long postId);
    boolean existsByUser_IdAndPost_Id(Long userId, Long postId);

    // 내 북마크 목록 (최신 저장순, 페이징)
    Page<Bookmark> findByUser_IdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
