package com.study.blogapp.repository;

import com.study.blogapp.domain.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// 알림 저장소
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 내 알림 목록 (최신순, 페이징)
    Page<Notification> findByRecipient_IdOrderByCreatedAtDesc(Long recipientId, Pageable pageable);

    // 안 읽은 알림 개수 (벨 뱃지용)
    long countByRecipient_IdAndReadFalse(Long recipientId);

    // 내 알림 전부 읽음 처리 (@Modifying: UPDATE/DELETE 쿼리임을 명시)
    @Modifying
    @Query("update Notification n set n.read = true where n.recipient.id = :uid and n.read = false")
    void markAllRead(@Param("uid") Long recipientId);
}
