package com.study.blogapp.repository;

import com.study.blogapp.domain.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// 태그 저장소
public interface TagRepository extends JpaRepository<Tag, Long> {

    // 이름으로 태그 조회 (글 저장 시 "이미 있는 태그면 재사용"하기 위해)
    Optional<Tag> findByName(String name);
}
