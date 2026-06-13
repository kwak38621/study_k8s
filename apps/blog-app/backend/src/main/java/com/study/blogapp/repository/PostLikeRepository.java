package com.study.blogapp.repository;

import com.study.blogapp.domain.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// 좋아요 저장소
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    // 특정 사용자가 특정 글에 누른 좋아요 찾기 (토글 판단용)
    Optional<PostLike> findByPost_IdAndUser_Id(Long postId, Long userId);

    // 특정 글의 좋아요 개수
    long countByPost_Id(Long postId);
}
