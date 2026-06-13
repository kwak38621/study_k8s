package com.study.blogapp.service;

import com.study.blogapp.domain.Category;
import com.study.blogapp.dto.CategoryCreateRequest;
import com.study.blogapp.dto.CategoryResponse;
import com.study.blogapp.exception.DuplicateException;
import com.study.blogapp.exception.NotFoundException;
import com.study.blogapp.repository.CategoryRepository;
import com.study.blogapp.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// 카테고리 비즈니스 로직 (PostService와 동일한 구조)
@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final PostRepository postRepository;

    // 생성: 이름 중복이면 409 + 카테고리 목록 캐시 무효화(개수·목록 바뀜)
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryResponse create(CategoryCreateRequest req) {
        // 같은 이름이 이미 있으면 중복 예외
        categoryRepository.findByName(req.name()).ifPresent(c -> {
            throw new DuplicateException("이미 존재하는 카테고리입니다: " + req.name());
        });
        Category saved = categoryRepository.save(new Category(req.name()));
        return CategoryResponse.of(saved, 0);   // 새 카테고리는 글 0개
    }

    // 전체 조회 (카테고리별 글 개수 포함 — 사이드바용)
    //  @Cacheable: 첫 호출만 DB 조회, 이후엔 Redis 캐시에서 바로 반환 (10분 TTL)
    @Cacheable(value = "categories")
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream()
                .map(c -> CategoryResponse.of(c, postRepository.countByCategory_Id(c.getId())))
                .toList();
    }

    // 삭제: 없으면 404 + 카테고리 목록 캐시 무효화
    @CacheEvict(value = "categories", allEntries = true)
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new NotFoundException("카테고리를 찾을 수 없습니다: " + id);
        }
        categoryRepository.deleteById(id);
    }
}
