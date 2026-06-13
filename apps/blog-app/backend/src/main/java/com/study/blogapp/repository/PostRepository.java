package com.study.blogapp.repository;

import com.study.blogapp.domain.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// 글 저장소 (DB 접근 계층)
public interface PostRepository extends JpaRepository<Post, Long> {

    // 검색 + 카테고리 필터 + 페이징 (한 쿼리로 처리)
    //  :q 가 null이면 검색 조건 무시, :categoryId 가 null이면 카테고리 조건 무시
    //  → 조건이 있을 때만 필터링되는 "동적 쿼리"
    @Query("""
            select p from Post p
            where (:q is null or p.title like concat('%', :q, '%') or p.content like concat('%', :q, '%'))
              and (:categoryId is null or p.category.id = :categoryId)
              and (:tag is null or :tag in (select t.name from p.tags t))
            """)
    Page<Post> search(@Param("q") String q, @Param("categoryId") Long categoryId,
                       @Param("tag") String tag, Pageable pageable);

    // 특정 사용자가 쓴 글 (내 글) — 페이징
    Page<Post> findByAuthor_Email(String email, Pageable pageable);

    // 카테고리별 글 개수 (사이드바 카운트용)
    long countByCategory_Id(Long categoryId);

    // Full-Text 검색 (MySQL ngram 인덱스 + MATCH...AGAINST)
    //  LIKE %키워드% 보다 빠르고, 관련도(relevance) 순으로 결과 정렬됨
    //  nativeQuery: JPQL이 아닌 실제 MySQL 문법 사용 → countQuery도 함께 줘야 페이징 동작
    @Query(value = """
            SELECT * FROM post
            WHERE MATCH(title, content) AGAINST(:q IN NATURAL LANGUAGE MODE)
            """,
            countQuery = """
            SELECT count(*) FROM post
            WHERE MATCH(title, content) AGAINST(:q IN NATURAL LANGUAGE MODE)
            """,
            nativeQuery = true)
    Page<Post> searchFullText(@Param("q") String q, Pageable pageable);

    // (기존) 카테고리별 / 제목 검색 — 유지
    List<Post> findByCategory_Id(Long categoryId);

    List<Post> findByTitleContaining(String keyword);
}
