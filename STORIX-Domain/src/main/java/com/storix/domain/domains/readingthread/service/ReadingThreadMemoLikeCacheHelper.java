package com.storix.domain.domains.readingthread.service;

import com.storix.common.utils.RedisKeyStatic;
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
public class ReadingThreadMemoLikeCacheHelper {

    private static final Duration TTL = Duration.ofHours(1);

    private final StringRedisTemplate redisTemplate;

    // 캐시에 있는 메모만 담는다. Redis 가 실패하면 빈 Map 이라 호출한 쪽이 전부 DB 에서 센다
    public Map<Long, Long> findAll(List<Long> memoIds) {
        Map<Long, Long> found = new HashMap<>();
        if (memoIds.isEmpty()) {
            return found;
        }
        try {
            List<String> values = redisTemplate.opsForValue().multiGet(memoIds.stream().map(this::key).toList());
            if (values == null) {
                return found;
            }
            for (int i = 0; i < memoIds.size(); i++) {
                if (values.get(i) != null) {
                    found.put(memoIds.get(i), Long.parseLong(values.get(i)));
                }
            }
            return found;
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("memoIds", memoIds)
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [ReadingThread] 메모 좋아요 수 캐시 조회 실패");
            return new HashMap<>();
        }
    }

    public void saveAll(Map<Long, Long> likeCounts) {
        if (likeCounts.isEmpty()) {
            return;
        }
        try {
            redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                StringRedisConnection stringConnection = (StringRedisConnection) connection;
                likeCounts.forEach((memoId, count) ->
                        stringConnection.setEx(key(memoId), TTL.toSeconds(), String.valueOf(count)));
                return null;
            });
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("memoIds", likeCounts.keySet())
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [ReadingThread] 메모 좋아요 수 캐시 저장 실패");
        }
    }

    public void evict(Long memoId) {
        try {
            redisTemplate.delete(key(memoId));
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("memoId", memoId)
                    .addKeyValue("cause", e.getMessage())
                    .log(">>> [ReadingThread] 메모 좋아요 수 캐시 삭제 실패");
        }
    }

    private String key(Long memoId) {
        return RedisKeyStatic.ReadingThread.MEMO_LIKE_COUNT_PREFIX + memoId;
    }
}
