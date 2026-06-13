package com.study.blogapp.service;

import com.study.blogapp.domain.Notification;
import com.study.blogapp.domain.NotificationType;
import com.study.blogapp.domain.User;
import com.study.blogapp.dto.NotificationResponse;
import com.study.blogapp.dto.PageResponse;
import com.study.blogapp.exception.NotFoundException;
import com.study.blogapp.repository.NotificationRepository;
import com.study.blogapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 알림 비즈니스 로직
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    // 알림 생성 (댓글/좋아요 서비스에서 호출)
    //  - 받는 사람이 없거나(예: 작성자 없는 옛 글) 본인 행동이면 알림 안 만듦
    public void notify(User recipient, NotificationType type, User actor, Long postId) {
        if (recipient == null || actor == null) return;
        if (recipient.getId().equals(actor.getId())) return;   // 내 글에 내가 → 알림 X
        notificationRepository.save(new Notification(recipient, type, actor.getNickname(), postId));
    }

    // 내 알림 목록
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(String email, int page, int size) {
        User user = findUser(email);
        Pageable pageable = PageRequest.of(page, size);
        return PageResponse.of(
                notificationRepository.findByRecipient_IdOrderByCreatedAtDesc(user.getId(), pageable),
                NotificationResponse::from);
    }

    // 안 읽은 알림 수
    @Transactional(readOnly = true)
    public long unreadCount(String email) {
        return notificationRepository.countByRecipient_IdAndReadFalse(findUser(email).getId());
    }

    // 전부 읽음 처리
    public void markAllRead(String email) {
        notificationRepository.markAllRead(findUser(email).getId());
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + email));
    }
}
