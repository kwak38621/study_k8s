package com.study.blogapp.service;

import com.study.blogapp.domain.Category;
import com.study.blogapp.domain.Post;
import com.study.blogapp.domain.Tag;
import com.study.blogapp.domain.User;
import com.study.blogapp.dto.PostCreateRequest;
import com.study.blogapp.dto.PostResponse;
import com.study.blogapp.dto.PageResponse;
import com.study.blogapp.dto.PostUpdateRequest;
import com.study.blogapp.exception.ForbiddenException;
import com.study.blogapp.exception.NotFoundException;
import com.study.blogapp.repository.CategoryRepository;
import com.study.blogapp.repository.PostRepository;
import com.study.blogapp.repository.TagRepository;
import com.study.blogapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// ─────────────────────────────────────────────────────────────
// PostService — "비즈니스 로직 계층"
//
//  역할: 글과 관련된 "실제 처리 규칙"을 담는 곳.
//   - Controller(HTTP)와 Repository(DB) 사이의 두뇌 역할.
//   - 여러 Repository를 조합 (글 만들 때 Category·Tag도 함께 다룸).
//   - DTO ↔ Entity 변환 담당.
//   - 트랜잭션 경계 (한 메서드 = 전부 성공 or 전부 롤백).
//
//  하면 안 되는 것: HTTP 코드(요청/응답 객체)를 직접 다루지 않음 → 그건 Controller 몫.
//
//  @Service             → 이 클래스가 "서비스 빈"임을 Spring에 알림 (stereotype 어노테이션)
//  @RequiredArgsConstructor → final 필드를 받는 생성자 자동 생성 → 의존성 주입(DI)
//  @Transactional       → 메서드 내 DB 작업을 하나의 트랜잭션으로 묶음
// ─────────────────────────────────────────────────────────────
@Service
@RequiredArgsConstructor
@Transactional
public class PostService {

    // DI(의존성 주입): 직접 new 하지 않고 Spring이 만들어 넣어준다.
    // final + @RequiredArgsConstructor → 생성자 주입 (테스트 쉽고 불변 보장)
    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    // ── 생성 ── (카테고리 글 개수 변경 → 카테고리 캐시 무효화)
    // authorEmail: 현재 로그인한 사용자의 이메일 (컨트롤러가 SecurityContext에서 꺼내 전달)
    @CacheEvict(value = "categories", allEntries = true)
    public PostResponse create(PostCreateRequest req, String authorEmail) {
        // 1) 카테고리 조회
        //    findById는 Optional<Category> 반환("있을 수도/없을 수도") → orElseThrow로
        //    "있으면 꺼내고 없으면 예외". null 반환 대신 NPE를 미연에 방지.
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new NotFoundException("카테고리를 찾을 수 없습니다: " + req.categoryId()));

        // 1-2) 작성자(현재 로그인 사용자) 조회
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + authorEmail));

        // 2) Post 엔티티 생성 (DTO → Entity), 작성자·썸네일 포함
        Post post = new Post(req.title(), req.content(), category, author, req.thumbnailUrl());

        // 3) 태그 처리: 이름으로 찾아보고 없으면 새로 만들어 붙임
        post.replaceTags(resolveTags(req.tagNames()));

        // 4) 저장 후 응답 DTO로 변환해서 반환 (Entity → DTO)
        Post saved = postRepository.save(post);
        return PostResponse.from(saved);
    }

    // ── 단건 조회 (조회수 +1) ──
    //  조회수를 올려야 하므로 readOnly 아님 → 더티 체킹으로 viewCount UPDATE
    public PostResponse findById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("글을 찾을 수 없습니다: " + id));
        post.increaseView();
        return PostResponse.from(post);
    }

    // ── 목록 조회: 검색(q) + 카테고리/태그 필터 + 정렬 + 페이징 ──
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> findAll(String q, Long categoryId, String tag, String sort, int page, int size) {
        // 정렬 기준 매핑 (전부 내림차순)
        Sort sortBy = switch (sort == null ? "latest" : sort) {
            case "views" -> Sort.by(Sort.Direction.DESC, "viewCount");   // 조회수순
            case "likes" -> Sort.by(Sort.Direction.DESC, "likeCount");   // 인기(좋아요)순
            default      -> Sort.by(Sort.Direction.DESC, "createdAt");   // 최신순
        };
        Pageable pageable = PageRequest.of(page, size, sortBy);
        // 빈 문자열은 null 취급 (조건 무시)
        String query = (q != null && !q.isBlank()) ? q : null;
        String tagParam = (tag != null && !tag.isBlank()) ? tag : null;
        Page<Post> result = postRepository.search(query, categoryId, tagParam, pageable);
        return PageResponse.of(result, PostResponse::from);
    }

    // ── Full-Text 검색 (관련도순) ──
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> searchFullText(String q, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);   // 정렬은 관련도(relevance) 기본
        Page<Post> result = postRepository.searchFullText(q, pageable);
        return PageResponse.of(result, PostResponse::from);
    }

    // ── 내가 쓴 글 (페이징) ──
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> findMine(String email, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.of(postRepository.findByAuthor_Email(email, pageable), PostResponse::from);
    }

    // ── 수정 ──
    // currentEmail: 현재 로그인 사용자 → 본인 글만 수정 가능
    public PostResponse update(Long id, PostUpdateRequest req, String currentEmail) {
        // 1) 수정 대상 글 조회
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("글을 찾을 수 없습니다: " + id));

        // 1-2) 권한 체크: 작성자 본인이 아니면 403
        if (!post.isAuthor(currentEmail)) {
            throw new ForbiddenException("본인 글만 수정할 수 있습니다.");
        }

        // 2) 카테고리 조회
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new NotFoundException("카테고리를 찾을 수 없습니다: " + req.categoryId()));

        // 3) 도메인 메서드로 내용·태그 변경
        //    더티 체킹: @Transactional 안에서 조회한 엔티티는 JPA가 감시 중 →
        //    값만 바꿔도 트랜잭션 끝날 때 자동 UPDATE. (그래서 save() 호출이 없다)
        post.update(req.title(), req.content(), category, req.thumbnailUrl());
        post.replaceTags(resolveTags(req.tagNames()));

        return PostResponse.from(post);
    }

    // ── 삭제 ── (카테고리 글 개수 변경 → 카테고리 캐시 무효화)
    // currentEmail: 현재 로그인 사용자 → 본인 글만 삭제 가능
    @CacheEvict(value = "categories", allEntries = true)
    public void delete(Long id, String currentEmail) {
        // 글 조회 (작성자 확인이 필요하므로 existsById 대신 실제 조회)
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("글을 찾을 수 없습니다: " + id));

        // 권한 체크: 작성자 본인이 아니면 403
        if (!post.isAuthor(currentEmail)) {
            throw new ForbiddenException("본인 글만 삭제할 수 있습니다.");
        }

        postRepository.delete(post);
    }

    // ── 내부 헬퍼: 태그 이름 목록 → Tag 엔티티 집합 ──
    // 이미 있는 태그는 재사용, 없는 태그만 새로 생성 (태그 중복 저장 방지)
    private Set<Tag> resolveTags(Set<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        if (tagNames == null) {
            return tags;
        }
        for (String name : tagNames) {
            // orElseGet: 있으면 기존 태그 재사용, 없으면 새로 만들어 저장 (중복 저장 방지)
            Tag tag = tagRepository.findByName(name)
                    .orElseGet(() -> tagRepository.save(new Tag(name)));
            tags.add(tag);
        }
        return tags;
    }
}
