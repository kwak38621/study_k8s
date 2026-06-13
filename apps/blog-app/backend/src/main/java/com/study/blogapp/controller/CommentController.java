package com.study.blogapp.controller;

import com.study.blogapp.dto.CommentCreateRequest;
import com.study.blogapp.dto.CommentResponse;
import com.study.blogapp.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 댓글 API
//  댓글은 글에 종속 → URL을 /api/posts/{postId}/comments 로 둠 (자원 계층 표현)
//  단, 삭제는 댓글 자체가 자원이므로 /api/comments/{id}
@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // 댓글 작성: POST /api/posts/{postId}/comments → 201 (인증 필요)
    @PostMapping("/api/posts/{postId}/comments")
    public ResponseEntity<CommentResponse> create(
            @PathVariable Long postId,
            @Valid @RequestBody CommentCreateRequest request,
            Authentication authentication
    ) {
        CommentResponse response = commentService.create(postId, request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 댓글 목록: GET /api/posts/{postId}/comments → 200 (공개)
    @GetMapping("/api/posts/{postId}/comments")
    public ResponseEntity<List<CommentResponse>> findByPost(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.findByPost(postId));
    }

    // 댓글 삭제: DELETE /api/comments/{id} → 204 (본인만)
    @DeleteMapping("/api/comments/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        commentService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
