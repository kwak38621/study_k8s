package com.study.blogapp.dto;

// 북마크 토글/상태 응답
//  bookmarked: 지금 내가 이 글을 북마크한 상태인지 (true=저장됨, false=해제됨)
public record BookmarkResponse(boolean bookmarked) {}
