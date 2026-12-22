package com.storix.domain.domains.readingthread.service;

import com.storix.common.utils.RedisKeyStatic;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStats;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReadingThreadStatsCacheHelper {

    private static final Duration TTL = Duration.ofHours(1);
    private static final String DELIMITER = ":";

    private final StringRedisTemplate redisTemplate;

    // 없거나 Redis 가 실패하면 null. 호출한 쪽이 DB 에서 센다
    public ReadingThreadStats find(Long threadId) {
        try {
            String cached = redisTemplate.opsForValue().get(key(threadId));
            if (cached == null) {
                return null;
            }
            return parse(cached);
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("threadId", threadId)
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [ReadingThread] 메모 통계 캐시 조회 실패");
            return null;
        }
    }

    // 서재 목록용. 캐시에 있는 타래만 담는다. Redis 가 실패하면 빈 Map
    public Map<Long, ReadingThreadStats> findAll(List<Long> threadIds) {
        Map<Long, ReadingThreadStats> found = new HashMap<>();
        if (threadIds.isEmpty()) {
            return found;
        }
        try {
            List<String> values = redisTemplate.opsForValue().multiGet(threadIds.stream().map(this::key).toList());
            if (values == null) {
                return found;
            }
            for (int i = 0; i < threadIds.size(); i++) {
                if (values.get(i) != null) {
                    found.put(threadIds.get(i), parse(values.get(i)));
                }
            }
            return found;
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("threadIds", threadIds)
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [ReadingThread] 메모 통계 캐시 여러 개 조회 실패");
            return new HashMap<>();
        }
    }

    public void saveAll(Map<Long, ReadingThreadStats> statsByThread) {
        if (statsByThread.isEmpty()) {
            return;
        }
        try {
            redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                StringRedisConnection stringConnection = (StringRedisConnection) connection;
                statsByThread.forEach((threadId, stats) ->
                        stringConnection.setEx(key(threadId), TTL.toSeconds(), format(stats)));
                return null;
            });
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("threadIds", statsByThread.keySet())
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [ReadingThread] 메모 통계 캐시 여러 개 저장 실패");
        }
    }

    public void save(Long threadId, ReadingThreadStats stats) {
        try {
            redisTemplate.opsForValue().set(key(threadId), format(stats), TTL);
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("threadId", threadId)
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [ReadingThread] 메모 통계 캐시 저장 실패");
        }
    }

    public void evict(Long threadId) {
        try {
            redisTemplate.delete(key(threadId));
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("threadId", threadId)
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [ReadingThread] 메모 통계 캐시 삭제 실패");
        }
    }

    private ReadingThreadStats parse(String cached) {
        String[] parts = cached.split(DELIMITER, -1);
        return new ReadingThreadStats(
                Long.parseLong(parts[0]),
                parts[1].isEmpty() ? null : Integer.valueOf(parts[1])
        );
    }

    private String format(ReadingThreadStats stats) {
        return stats.memoCount() + DELIMITER + (stats.lastEpisode() == null ? "" : stats.lastEpisode());
    }

    private String key(Long threadId) {
        return RedisKeyStatic.ReadingThread.STATS_PREFIX + threadId;
    }
}
