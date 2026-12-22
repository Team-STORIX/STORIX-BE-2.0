package com.storix.domain.domains.library.service;

import com.storix.common.utils.RedisKeyStatic;
import com.storix.domain.domains.library.dto.LibraryCounts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class LibraryCountCacheHelper {

    private static final Duration TTL = Duration.ofHours(1);
    private static final String DELIMITER = ":";

    private final StringRedisTemplate redisTemplate;

    // 없거나 Redis 가 실패하면 null. 호출한 쪽이 DB 에서 센다
    public LibraryCounts findCounts(Long userId) {
        try {
            String cached = redisTemplate.opsForValue().get(countsKey(userId));
            if (cached == null) {
                return null;
            }
            String[] parts = cached.split(DELIMITER);
            return new LibraryCounts(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("userId", userId)
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [Library] 작품 수 캐시 조회 실패");
            return null;
        }
    }

    public void saveCounts(Long userId, LibraryCounts counts) {
        try {
            String value = counts.allCount() + DELIMITER + counts.ratingCount() + DELIMITER + counts.readingThreadCount();
            redisTemplate.opsForValue().set(countsKey(userId), value, TTL);
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("userId", userId)
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [Library] 작품 수 캐시 저장 실패");
        }
    }

    public void evictCounts(Long userId) {
        try {
            redisTemplate.delete(countsKey(userId));
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("userId", userId)
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [Library] 작품 수 캐시 삭제 실패");
        }
    }

    private String countsKey(Long userId) {
        return RedisKeyStatic.Library.COUNTS_PREFIX + userId;
    }
}
