package com.study.blogapp.controller;

import com.study.blogapp.dto.NotificationResponse;
import com.study.blogapp.dto.PageResponse;
import com.study.blogapp.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// 알림 API — 모두 인증 필요 (/api/notifications/**)
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // 내 알림 목록: GET /api/notifications?page=&size=
    @GetMapping
    public ResponseEntity<PageResponse<NotificationResponse>> list(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(notificationService.list(authentication.getName(), page, size));
    }

    // 안 읽은 알림 수: GET /api/notifications/unread-count → { count }
    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount(Authentication authentication) {
        return ResponseEntity.ok(Map.of("count", notificationService.unreadCount(authentication.getName())));
    }

    // 전부 읽음 처리: POST /api/notifications/read → 204
    @PostMapping("/read")
    public ResponseEntity<Void> markAllRead(Authentication authentication) {
        notificationService.markAllRead(authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
