package com.storix.domain.domains.favorite.adaptor;

import com.storix.domain.domains.favorite.domain.FavoriteWorks;
import com.storix.domain.domains.favorite.dto.FavoriteWorksWithCreatedAt;
import com.storix.domain.domains.favorite.repository.FavoriteWorksRepository;
import com.storix.domain.domains.favorite.exception.DuplicateFavoriteWorksRequestException;
import com.storix.domain.domains.favorite.exception.InvalidFavoriteWorksRequestException;
import com.storix.domain.domains.works.dto.WorksMoveCount;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FavoriteWorksAdaptor {

    private final FavoriteWorksRepository favoriteWorksRepository;

    // 온보딩 관심 작품 리스트 저장
    public void saveFavoriteWorks(Long userId, Set<Long> worksIds) {
        List<FavoriteWorks> entities = worksIds.stream()
                .map(worksId -> new FavoriteWorks(userId, worksId))
                .toList();

        favoriteWorksRepository.saveAll(entities);
    }

    // 관심 작품 리스트 제거
    public void deleteFavoriteWorks(Long userId) {
        favoriteWorksRepository.deleteByUserId(userId);
    }

    // 작품 상세 관심 작품 여부 조회
    public boolean isFavoriteWorksAlreadySelected(Long userId, Long worksId) {
        return favoriteWorksRepository.existsByUserIdAndWorksId(userId, worksId);
    }

    // 작품 상세 관심 작품 저장
    public void saveSingleFavoriteWorks(Long userId, Long worksId) {
        try {
            favoriteWorksRepository.saveAndFlush(new FavoriteWorks(userId, worksId));
        } catch (DataIntegrityViolationException e) {
            // 병렬 요청 처리
            throw DuplicateFavoriteWorksRequestException.EXCEPTION;
        }
    }

    // 작품 상세 관심 작품 제거
    public void deleteSingleFavoriteWorks(Long userId, Long worksId) {
        int isDeleted = favoriteWorksRepository.deleteSingleFavoriteWorks(userId, worksId);
        if (isDeleted == 0) {
            throw InvalidFavoriteWorksRequestException.EXCEPTION;
        }
    }

    // 관심 작품 등록수 조회
    public int countFavoriteWorks(Long userId) {
        return favoriteWorksRepository.countByUserId(userId);
    }

    // 관심 작품 리스트 조회
    public Slice<Long> findSliceFavoriteWorksId(Long userId, Pageable pageable) {
        return favoriteWorksRepository.findWorksIdsByUserId(userId, pageable);
    }

    public List<Long> findRecentFavoriteWorksIds(Long userId, int limit) {
        return favoriteWorksRepository.findRecentWorksIdsByUserId(userId, PageRequest.of(0, limit));
    }

    public List<Long> findAllFavoriteWorksIdsByUserId(Long userId) {
        return favoriteWorksRepository.findAllWorksIdsByUserId(userId);
    }

    public List<FavoriteWorksWithCreatedAt> findAllWithCreatedAtByUserId(Long userId) {
        return favoriteWorksRepository.findAllWithCreatedAtByUserId(userId);
    }

    /** 작품 병합 — 양쪽 모두 관심작품에 넣은 유저는 drop 쪽을 삭제 후 이동, 그 유저 목록도 돌려줌 */
    public WorksMoveCount moveWorks(Long fromWorksId, Long toWorksId) {
        Set<Long> existingUserIds = Set.copyOf(favoriteWorksRepository.findUserIdsByWorksId(toWorksId));
        List<Long> duplicatedUserIds = favoriteWorksRepository.findUserIdsByWorksId(fromWorksId).stream()
                .filter(existingUserIds::contains)
                .toList();
        int removed = duplicatedUserIds.isEmpty() ? 0 : favoriteWorksRepository.deleteByWorksIdAndUserIds(fromWorksId, duplicatedUserIds);
        return new WorksMoveCount(favoriteWorksRepository.moveWorks(fromWorksId, toWorksId), removed, duplicatedUserIds);
    }

    /** 작품 삭제 */
    public long countByWorksId(Long worksId) {
        return favoriteWorksRepository.countByWorksId(worksId);
    }
}
