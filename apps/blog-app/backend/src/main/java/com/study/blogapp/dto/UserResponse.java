package com.study.blogapp.dto;

import com.study.blogapp.domain.User;

// 회원 정보 응답 DTO (password 절대 노출 X)
public record UserResponse(Long id, String email, String nickname) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getNickname());
    }
}
