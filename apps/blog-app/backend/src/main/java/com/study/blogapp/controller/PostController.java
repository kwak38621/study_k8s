package com.study.blogapp.controller;

import com.study.blogapp.dto.PageResponse;
import com.study.blogapp.dto.PostCreateRequest;
import com.study.blogapp.dto.PostResponse;
import com.study.blogapp.dto.PostUpdateRequest;
import com.study.blogapp.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// ─────────────────────────────────────────────────────────────
// PostController — "HTTP 요청을 받는 입구"
//
//  역할: 클라이언트의 HTTP 요청을 받아 → Service 호출 → 결과를 HTTP 응답으로 반환.
//   - URL과 HTTP 메서드(GET/POST/PUT/DELETE)를 자바 메서드에 매핑.
//   - 요청 JSON을 DTO로 변환 + 검증(@Valid).
//   - 적절한 상태코드(200/201/204)로 응답.
//
//  하면 안 되는 것: 비즈니스 로직 X, DB 직접 접근 X → 무조건 Service에 위임.
//
//  @RestController        → 이 클래스가 REST 컨트롤러 (반환값을 JSON 본문으로)
//  @RequestMapping        → 이 컨트롤러의 공통 URL 접두사 (/api/posts)
//  @RequiredArgsConstructor → Service를 생성자 주입
// ─────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // 생성: POST /api/posts → 201 Created
    // @Valid: DTO의 검증 어노테이션(@NotBlank 등) 실행 / @RequestBody: 요청 JSON → DTO
    // Authentication: JwtAuthenticationFilter가 심어둔 인증 정보. getName() = 로그인 이메일
    @PostMapping
    public ResponseEntity<PostResponse> create(
            @Valid @RequestBody PostCreateRequest request,
            Authentication authentication
    ) {
        PostResponse response = postService.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 목록 조회: GET /api/posts?page=&size=&q=&categoryId= → 200 OK
    //  @RequestParam(required=false): 없으면 null/기본값 → 검색·필터 선택적
    @GetMapping
    public ResponseEntity<PageResponse<PostResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "latest") String sort   // latest | views | likes
    ) {
        return ResponseEntity.ok(postService.findAll(q, categoryId, tag, sort, page, size));
    }

    // Full-Text 검색: GET /api/posts/search?q=&page=&size= → 200 (공개)
    //  ?q= 만 받아 관련도순 검색 (카테고리/태그/정렬 없이 순수 검색 결과)
    @GetMapping("/search")
    public ResponseEntity<PageResponse<PostResponse>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return ResponseEntity.ok(postService.searchFullText(q, page, size));
    }

    // 내가 쓴 글: GET /api/posts/mine → 200 (인증 필요)
    //  ※ /{id}보다 먼저 매핑돼야 함 (Spring은 구체 경로 우선이라 OK)
    @GetMapping("/mine")
    public ResponseEntity<PageResponse<PostResponse>> mine(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(postService.findMine(authentication.getName(), page, size));
    }

    // 단건 조회: GET /api/posts/{id} → 200 OK (조회수 +1)
    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(postService.findById(id));
    }

    // 수정: PUT /api/posts/{id} → 200 OK (본인 글만)
    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody PostUpdateRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(postService.update(id, request, authentication.getName()));
    }

    // 삭제: DELETE /api/posts/{id} → 204 No Content (본인 글만)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        postService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
