package com.study.blogapp.service;

import com.study.blogapp.domain.Tag;
import com.study.blogapp.dto.TagCreateRequest;
import com.study.blogapp.dto.TagResponse;
import com.study.blogapp.exception.DuplicateException;
import com.study.blogapp.exception.NotFoundException;
import com.study.blogapp.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// 태그 비즈니스 로직 (CategoryService와 동일 구조)
@Service
@RequiredArgsConstructor
@Transactional
public class TagService {

    private final TagRepository tagRepository;

    // 생성: 이름 중복이면 409
    public TagResponse create(TagCreateRequest req) {
        tagRepository.findByName(req.name()).ifPresent(t -> {
            throw new DuplicateException("이미 존재하는 태그입니다: " + req.name());
        });
        Tag saved = tagRepository.save(new Tag(req.name()));
        return TagResponse.from(saved);
    }

    // 전체 조회
    @Transactional(readOnly = true)
    public List<TagResponse> findAll() {
        return tagRepository.findAll().stream()
                .map(TagResponse::from)
                .toList();
    }

    // 삭제: 없으면 404
    public void delete(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new NotFoundException("태그를 찾을 수 없습니다: " + id);
        }
        tagRepository.deleteById(id);
    }
}
