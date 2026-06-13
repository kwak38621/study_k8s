package com.study.blogapp.repository;

import com.study.blogapp.domain.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// 댓글 저장소
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // 특정 글의 댓글 목록 (오래된 순)
    List<Comment> findByPost_IdOrderByCreatedAtAsc(Long postId);
}
