package com.storix.domain.domains.search.service;

import com.storix.common.utils.RedisKeyStatic;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class WorksAiIndexedIdsCacheHelper {

    private static final String NEXT_KEY = RedisKeyStatic.Search.WORKS_AI_INDEXED_IDS + ":next";
    private static final int ADD_CHUNK_SIZE = 1_000;

    private final StringRedisTemplate redisTemplate;

    public Set<Long> load() {
        try {
            Set<String> members = redisTemplate.opsForSet().members(RedisKeyStatic.Search.WORKS_AI_INDEXED_IDS);
            if (members == null) {
                return Set.of();
            }
            return members.stream().map(Long::valueOf).collect(Collectors.toSet());
        } catch (Exception e) {
            log.atWarn().addKeyValue("cause", e.getMessage()).log(">>> [AiIndex] 지난 색인 목록 조회 실패");
            return Set.of();
        }
    }

    public void replace(Collection<Long> worksIds) {
        try {
            redisTemplate.delete(NEXT_KEY);
            if (worksIds.isEmpty()) {
                redisTemplate.delete(RedisKeyStatic.Search.WORKS_AI_INDEXED_IDS);
                return;
            }
            List<String> members = worksIds.stream().map(String::valueOf).toList();
            for (int from = 0; from < members.size(); from += ADD_CHUNK_SIZE) {
                List<String> chunk = members.subList(from, Math.min(from + ADD_CHUNK_SIZE, members.size()));
                redisTemplate.opsForSet().add(NEXT_KEY, chunk.toArray(String[]::new));
            }
            redisTemplate.rename(NEXT_KEY, RedisKeyStatic.Search.WORKS_AI_INDEXED_IDS);
        } catch (Exception e) {
            log.atWarn().addKeyValue("cause", e.getMessage()).log(">>> [AiIndex] 색인 목록 저장 실패");
        }
    }
}
