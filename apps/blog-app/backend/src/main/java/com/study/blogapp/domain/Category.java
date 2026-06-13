package com.study.blogapp.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 카테고리 엔티티
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // 외부에서 무분별한 new 막기
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // MySQL auto_increment 방식
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    // 생성자: 이름만 받아서 생성
    public Category(String name) {
        this.name = name;
    }
}
