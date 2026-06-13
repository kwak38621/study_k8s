package com.study.blogapp.domain;

// 사용자 권한 등급 (enum: 정해진 값들만 가질 수 있는 타입)
//   USER  = 일반 사용자
//   ADMIN = 관리자
// Spring Security에서 권한은 보통 "ROLE_" 접두사를 붙이는 관례가 있음 (나중에 사용)
public enum Role {
    USER, ADMIN
}
