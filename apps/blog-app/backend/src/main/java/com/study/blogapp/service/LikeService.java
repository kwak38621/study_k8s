package com.study.blogapp.service;

import com.study.blogapp.domain.NotificationType;
import com.study.blogapp.domain.Post;
import com.study.blogapp.domain.PostLike;
import com.study.blogapp.domain.User;
import com.study.blogapp.dto.LikeResponse;
import com.study.blogapp.exception.NotFoundException;
import com.study.blogapp.repository.PostLikeRepository;
import com.study.blogapp.repository.PostRepository;
import com.study.blogapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

// 좋아요 비즈니스 로직 (토글)
@Service
@RequiredArgsConstructor
@Transactional
public class LikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    // 토글: 이미 눌렀으면 취소, 안 눌렀으면 좋아요
    public LikeResponse toggle(Long postId, String userEmail) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("글을 찾을 수 없습니다: " + postId));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + userEmail));

        // 기존 좋아요가 있는지 확인
        Optional<PostLike> existing = postLikeRepository.findByPost_IdAndUser_Id(postId, user.getId());

        boolean liked;
        if (existing.isPresent()) {
            postLikeRepository.delete(existing.get());   // 이미 눌렀음 → 취소
            post.decreaseLike();                          // 비정규화 카운터 동기화
            liked = false;
        } else {
            postLikeRepository.save(new PostLike(post, user));   // 새로 좋아요
            post.increaseLike();
            liked = true;
            // 좋아요 누른 경우에만 글 작성자에게 알림 (취소 땐 X, 본인 좋아요는 스킵)
            notificationService.notify(post.getAuthor(), NotificationType.LIKE, user, post.getId());
        }

        return new LikeResponse(liked, post.getLikeCount());
    }

    // 좋아요 수 조회 (공개)
    @Transactional(readOnly = true)
    public long count(Long postId) {
        return postLikeRepository.countByPost_Id(postId);
    }
}
