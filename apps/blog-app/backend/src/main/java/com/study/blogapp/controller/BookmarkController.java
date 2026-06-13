package com.study.blogapp.controller;

import com.study.blogapp.dto.BookmarkResponse;
import com.study.blogapp.dto.PageResponse;
import com.study.blogapp.dto.PostResponse;
import com.study.blogapp.service.BookmarkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// 북마크 API — 모두 /api/bookmarks/** (인증 필요: 사용자별 데이터)
@RestController
@RequestMapping("/api/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;

    // 토글: POST /api/bookmarks/{postId} → { bookmarked }
    @PostMapping("/{postId}")
    public ResponseEntity<BookmarkResponse> toggle(@PathVariable Long postId, Authentication authentication) {
        return ResponseEntity.ok(bookmarkService.toggle(postId, authentication.getName()));
    }

    // 상태 조회: GET /api/bookmarks/{postId}/status → { bookmarked } (상세 페이지 초기 상태)
    @GetMapping("/{postId}/status")
    public ResponseEntity<BookmarkResponse> status(@PathVariable Long postId, Authentication authentication) {
        return ResponseEntity.ok(bookmarkService.isBookmarked(postId, authentication.getName()));
    }

    // 내 북마크 목록: GET /api/bookmarks?page=&size=
    @GetMapping
    public ResponseEntity<PageResponse<PostResponse>> myBookmarks(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return ResponseEntity.ok(bookmarkService.findMyBookmarks(authentication.getName(), page, size));
    }
}
