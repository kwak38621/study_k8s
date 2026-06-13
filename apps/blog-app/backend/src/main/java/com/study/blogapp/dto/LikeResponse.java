package com.study.blogapp.dto;

// 좋아요 토글 응답 DTO
//  liked: 지금 내가 이 글을 좋아요한 상태인지 (true=눌림, false=취소됨)
//  likeCount: 이 글의 전체 좋아요 수
public record LikeResponse(boolean liked, long likeCount) {}
