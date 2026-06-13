package com.study.blogapp.service;

import com.study.blogapp.domain.Bookmark;
import com.study.blogapp.domain.Post;
import com.study.blogapp.domain.User;
import com.study.blogapp.dto.BookmarkResponse;
import com.study.blogapp.dto.PageResponse;
import com.study.blogapp.dto.PostResponse;
import com.study.blogapp.exception.NotFoundException;
import com.study.blogapp.repository.BookmarkRepository;
import com.study.blogapp.repository.PostRepository;
import com.study.blogapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

// 북마크 비즈니스 로직 (좋아요 토글과 유사)
@Service
@RequiredArgsConstructor
@Transactional
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    // 토글: 이미 저장했으면 해제, 아니면 저장
    public BookmarkResponse toggle(Long postId, String userEmail) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("글을 찾을 수 없습니다: " + postId));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + userEmail));

        Optional<Bookmark> existing = bookmarkRepository.findByUser_IdAndPost_Id(user.getId(), postId);
        if (existing.isPresent()) {
            bookmarkRepository.delete(existing.get());
            return new BookmarkResponse(false);
        }
        bookmarkRepository.save(new Bookmark(user, post));
        return new BookmarkResponse(true);
    }

    // 현재 사용자가 이 글을 북마크했는지 (상세 페이지 초기 상태용)
    @Transactional(readOnly = true)
    public BookmarkResponse isBookmarked(Long postId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + userEmail));
        return new BookmarkResponse(bookmarkRepository.existsByUser_IdAndPost_Id(user.getId(), postId));
    }

    // 내가 저장한 글 목록 (최신 저장순, 페이징)
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> findMyBookmarks(String userEmail, int page, int size) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + userEmail));
        Pageable pageable = PageRequest.of(page, size);
        // 북마크 → 그 안의 글(Post)을 PostResponse로 변환
        return PageResponse.of(
                bookmarkRepository.findByUser_IdOrderByCreatedAtDesc(user.getId(), pageable),
                b -> PostResponse.from(b.getPost()));
    }
}
