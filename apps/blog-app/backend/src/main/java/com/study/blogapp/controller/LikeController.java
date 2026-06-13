package com.study.blogapp.controller;

import com.study.blogapp.dto.LikeResponse;
import com.study.blogapp.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// 좋아요 API
@RestController
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    // 좋아요 토글: POST /api/posts/{postId}/like → 200 (인증 필요)
    //  누르면 좋아요, 또 누르면 취소 → 결과(liked, likeCount) 반환
    @PostMapping("/api/posts/{postId}/like")
    public ResponseEntity<LikeResponse> toggle(
            @PathVariable Long postId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(likeService.toggle(postId, authentication.getName()));
    }

    // 좋아요 수 조회: GET /api/posts/{postId}/like/count → 200 (공개)
    @GetMapping("/api/posts/{postId}/like/count")
    public ResponseEntity<Long> count(@PathVariable Long postId) {
        return ResponseEntity.ok(likeService.count(postId));
    }
}
