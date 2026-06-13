package com.study.blogapp.service;

import com.study.blogapp.domain.Comment;
import com.study.blogapp.domain.NotificationType;
import com.study.blogapp.domain.Post;
import com.study.blogapp.domain.User;
import com.study.blogapp.dto.CommentCreateRequest;
import com.study.blogapp.dto.CommentResponse;
import com.study.blogapp.exception.ForbiddenException;
import com.study.blogapp.exception.NotFoundException;
import com.study.blogapp.repository.CommentRepository;
import com.study.blogapp.repository.PostRepository;
import com.study.blogapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// 댓글 비즈니스 로직
@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    // 댓글/답글 작성: 글 + 작성자 확인 후 저장 (parentId 있으면 답글)
    public CommentResponse create(Long postId, CommentCreateRequest req, String authorEmail) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("글을 찾을 수 없습니다: " + postId));
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + authorEmail));

        Comment saved;
        if (req.parentId() != null) {
            Comment parent = commentRepository.findById(req.parentId())
                    .orElseThrow(() -> new NotFoundException("부모 댓글을 찾을 수 없습니다: " + req.parentId()));
            // 1단계 깊이 유지: 답글에 단 답글은 같은 최상위 댓글에 붙임 (평탄화)
            Comment root = parent.isRoot() ? parent : parent.getParent();
            saved = commentRepository.save(new Comment(req.content(), post, author, root));
        } else {
            saved = commentRepository.save(new Comment(req.content(), post, author));
        }
        post.increaseComment();   // 비정규화 댓글 수 +1 (답글 포함)
        // 글 작성자에게 댓글 알림 (본인 댓글이면 NotificationService가 알아서 스킵)
        notificationService.notify(post.getAuthor(), NotificationType.COMMENT, author, post.getId());
        return CommentResponse.leaf(saved);
    }

    // 특정 글의 댓글 목록 (공개) — 최상위 댓글 + 답글 중첩
    @Transactional(readOnly = true)
    public List<CommentResponse> findByPost(Long postId) {
        List<Comment> all = commentRepository.findByPost_IdOrderByCreatedAtAsc(postId);
        // 답글들을 부모 id별로 묶음 (프록시의 getId()는 쿼리 없이 가능)
        Map<Long, List<CommentResponse>> repliesByParent = all.stream()
                .filter(c -> !c.isRoot())
                .collect(Collectors.groupingBy(
                        c -> c.getParent().getId(),
                        Collectors.mapping(CommentResponse::leaf, Collectors.toList())));
        // 최상위 댓글에 자기 답글들을 붙여 반환
        return all.stream()
                .filter(Comment::isRoot)
                .map(c -> CommentResponse.withReplies(c, repliesByParent.getOrDefault(c.getId(), List.of())))
                .toList();
    }

    // 댓글 삭제: 본인 댓글만
    public void delete(Long commentId, String currentEmail) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("댓글을 찾을 수 없습니다: " + commentId));
        if (!comment.isAuthor(currentEmail)) {
            throw new ForbiddenException("본인 댓글만 삭제할 수 있습니다.");
        }
        comment.getPost().decreaseComment();   // 비정규화 댓글 수 -1
        commentRepository.delete(comment);
    }
}
