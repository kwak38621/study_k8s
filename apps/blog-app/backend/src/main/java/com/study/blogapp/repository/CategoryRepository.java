package com.study.blogapp.repository;

import com.study.blogapp.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// 카테고리 저장소 (PostRepository와 동일 패턴)
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // 이름으로 카테고리 조회 (있을 수도/없을 수도 있어 Optional)
    Optional<Category> findByName(String name);
}
