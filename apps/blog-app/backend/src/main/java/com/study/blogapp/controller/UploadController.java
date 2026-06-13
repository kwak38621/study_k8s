package com.study.blogapp.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

// 이미지 업로드 API
//  POST /api/uploads (multipart) → 파일 저장 후 { "url": "/uploads/파일명" } 반환
//  인증 필요 (SecurityConfig의 anyRequest().authenticated()에 해당)
@RestController
@RequestMapping("/api/uploads")
public class UploadController {

    @Value("${app.upload-dir}")
    private String uploadDir;

    @PostMapping
    public ResponseEntity<Map<String, String>> upload(
            @RequestParam("file") MultipartFile file,
            Authentication authentication   // 로그인 사용자만 (값 자체는 안 써도 인증 보장)
    ) throws IOException {
        // 이미지 파일만 허용
        String contentType = file.getContentType();
        if (file.isEmpty() || contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body(Map.of("message", "이미지 파일만 업로드할 수 있습니다."));
        }

        // 원본 확장자 유지하면서 UUID로 새 파일명 (이름 충돌·한글 깨짐 방지)
        String original = file.getOriginalFilename();
        String ext = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf('.')) : "";
        String filename = UUID.randomUUID() + ext;

        // 저장 폴더 보장 후 저장
        Path dir = Paths.get(uploadDir).toAbsolutePath();
        Files.createDirectories(dir);
        file.transferTo(dir.resolve(filename));

        // 정적 서빙 경로 반환
        return ResponseEntity.ok(Map.of("url", "/uploads/" + filename));
    }
}
