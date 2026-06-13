package com.study.blogapp.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

// ─────────────────────────────────────────────────────────────
// 앱 시작 시 post(title, content)에 Full-Text 인덱스를 보장 생성
//  - JPA(ddl-auto)는 FULLTEXT 인덱스를 자동으로 안 만들어줘서 직접 생성
//  - 한글 검색을 위해 ngram 파서 사용 (공백 없는 한글도 토큰화)
//  - 이미 있으면 건너뜀 (information_schema로 존재 확인)
// ─────────────────────────────────────────────────────────────
@Slf4j
@Component
@RequiredArgsConstructor
public class FullTextIndexInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        Integer exists = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM information_schema.STATISTICS
                WHERE table_schema = DATABASE() AND table_name = 'post' AND index_name = 'ft_post'
                """, Integer.class);

        if (exists != null && exists > 0) {
            log.info("Full-Text 인덱스(ft_post) 이미 존재 — 건너뜀");
            return;
        }
        // ngram 파서로 title+content 풀텍스트 인덱스 생성
        jdbcTemplate.execute("ALTER TABLE post ADD FULLTEXT INDEX ft_post (title, content) WITH PARSER ngram");
        log.info("Full-Text 인덱스(ft_post) 생성 완료");
    }
}
