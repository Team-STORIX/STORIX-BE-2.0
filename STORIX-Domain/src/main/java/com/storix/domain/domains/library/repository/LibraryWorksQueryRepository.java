package com.storix.domain.domains.library.repository;

import com.storix.domain.domains.library.domain.LibraryFilter;
import com.storix.domain.domains.library.domain.LibrarySortType;
import com.storix.domain.domains.library.dto.LibraryWorksRow;
import com.storix.domain.domains.plus.domain.Rating;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

// 서재 = 지우지 않은 리뷰가 있거나 읽는 타래가 있는 작품. 두 테이블을 작품 기준으로 합친다
@Repository
@RequiredArgsConstructor
public class LibraryWorksQueryRepository {

    private static final String LIBRARY_WORKS =
            "SELECT works_id FROM review WHERE library_user_id = :userId AND deleted = false " +
            "UNION " +
            "SELECT works_id FROM reading_threads WHERE user_id = :userId";

    private static final String SELECT_ROWS =
            "SELECT x.works_id, r.review_id, r.rating, t.reading_thread_id, t.is_public AS thread_is_public " +
            "FROM (" + LIBRARY_WORKS + ") x " +
            "LEFT JOIN review r ON r.library_user_id = :userId AND r.works_id = x.works_id AND r.deleted = false " +
            "LEFT JOIN reading_threads t ON t.user_id = :userId AND t.works_id = x.works_id " +
            "LEFT JOIN (" +
            "    SELECT reading_thread_id, MAX(created_at) AS last_memo_at " +
            "    FROM reading_thread_memos WHERE user_id = :userId GROUP BY reading_thread_id" +
            ") lm ON lm.reading_thread_id = t.reading_thread_id ";

    // 타래가 없으면 별점 · 리뷰 등록일시, 리뷰 본문 없이 별점만 있으면 최신 메모 추가일시,
    // 리뷰 본문까지 있으면 리뷰 등록일시와 최신 메모 추가일시 중 더 최근
    private static final String LATEST_ACTIVITY_AT =
            "CASE " +
            "WHEN lm.last_memo_at IS NULL THEN r.created_at " +
            "WHEN r.review_id IS NULL OR TRIM(r.content) = '' THEN lm.last_memo_at " +
            "ELSE GREATEST(r.created_at, lm.last_memo_at) END";

    private static final RowMapper<LibraryWorksRow> ROW_MAPPER = (rs, rowNum) -> new LibraryWorksRow(
            rs.getLong("works_id"),
            rs.getObject("review_id", Long.class),
            Rating.from(rs.getBigDecimal("rating")),
            rs.getObject("reading_thread_id", Long.class),
            rs.getObject("thread_is_public", Boolean.class)
    );

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public List<LibraryWorksRow> findPage(Long userId, LibraryFilter filter, LibrarySortType sort, long offset, int limit) {
        String sql = SELECT_ROWS + where(filter) + " ORDER BY " + orderBy(filter, sort) + " LIMIT :limit OFFSET :offset";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("limit", limit)
                .addValue("offset", offset);
        return jdbcTemplate.query(sql, params, ROW_MAPPER);
    }

    public List<LibraryWorksRow> findAll(Long userId) {
        return jdbcTemplate.query(SELECT_ROWS, new MapSqlParameterSource("userId", userId), ROW_MAPPER);
    }

    public int countAll(Long userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM (" + LIBRARY_WORKS + ") x",
                new MapSqlParameterSource("userId", userId),
                Integer.class);
        return count == null ? 0 : count;
    }

    private String where(LibraryFilter filter) {
        return switch (filter) {
            case ALL -> "";
            case RATING -> "WHERE r.review_id IS NOT NULL";
            case READING_THREAD -> "WHERE t.reading_thread_id IS NOT NULL";
        };
    }

    // 별점순은 별점 없는 작품을 맨 뒤로 두고, 별점이 같거나 없는 작품끼리는 그 필터의 기본순을 따른다
    private String orderBy(LibraryFilter filter, LibrarySortType sort) {
        String latest = switch (filter) {
            case ALL -> LATEST_ACTIVITY_AT + " DESC";
            case RATING -> "r.created_at DESC";
            case READING_THREAD -> "lm.last_memo_at DESC";
        } + ", x.works_id DESC";

        return switch (sort) {
            case LATEST -> latest;
            case DESC_RATING -> "r.rating IS NULL, r.rating DESC, " + latest;
            case ASC_RATING -> "r.rating IS NULL, r.rating ASC, " + latest;
        };
    }
}
