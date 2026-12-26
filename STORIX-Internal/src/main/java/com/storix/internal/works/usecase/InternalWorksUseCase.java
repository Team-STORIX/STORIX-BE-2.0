package com.storix.internal.works.usecase;

import com.storix.internal.works.controller.dto.HashtagRemoveRequest;
import com.storix.internal.works.controller.dto.WorksDeleteRequest;
import com.storix.internal.works.controller.dto.WorksHashtagRemoveRequest;
import com.storix.internal.works.controller.dto.WorksImportRequest;
import com.storix.internal.works.controller.dto.WorksMergeRequest;
import com.storix.internal.works.controller.dto.WorksPlatformRemoveRequest;
import com.storix.internal.works.controller.dto.WorksRenameRequest;
import com.storix.common.annotation.UseCase;
import com.storix.domain.domains.hashtag.service.HashtagCacheHelper;
import com.storix.domain.domains.onboarding.service.OnboardingWorksHelper;
import com.storix.domain.domains.search.publisher.WorksAiIndexPublisher;
import com.storix.domain.domains.search.service.WorksIndexService;
import com.storix.domain.domains.works.dto.HashtagRemoveResult;
import com.storix.domain.domains.works.dto.WorksArtistInfoPage;
import com.storix.domain.domains.works.dto.WorksDeleteResult;
import com.storix.domain.domains.works.dto.WorksEnumCatalogResponse;
import com.storix.domain.domains.works.dto.WorksHashtagRemoveResult;
import com.storix.domain.domains.works.dto.WorksImportResult;
import com.storix.domain.domains.works.dto.WorksMergeResult;
import com.storix.domain.domains.works.dto.WorksPlatformRemoveResult;
import com.storix.domain.domains.works.dto.WorksRenameResult;
import com.storix.domain.domains.works.exception.WorksImportInProgressException;
import com.storix.domain.domains.works.service.WorksDeleteService;
import com.storix.domain.domains.works.service.WorksImportLockHelper;
import com.storix.domain.domains.works.service.WorksImportService;
import com.storix.domain.domains.works.service.WorksMergeService;
import com.storix.domain.domains.works.service.WorksService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class InternalWorksUseCase {

    private final WorksImportService worksImportService;
    private final WorksIndexService worksIndexService;
    private final WorksAiIndexPublisher worksAiIndexPublisher;
    private final HashtagCacheHelper hashtagCacheHelper;
    private final WorksMergeService worksMergeService;
    private final WorksDeleteService worksDeleteService;
    private final WorksImportLockHelper worksImportLockHelper;
    private final OnboardingWorksHelper onboardingWorksHelper;
    private final WorksService worksService;

    // 작품 enum 카탈로그 조회
    public WorksEnumCatalogResponse getEnumCatalog() {
        return WorksEnumCatalogResponse.create();
    }

    // 검수 통과 작품 적재
    public List<WorksImportResult> importWorks(WorksImportRequest request) {
        List<WorksImportResult> results = worksImportService.importAll(request.toItems());

        // 작품 검색 재색인
        List<Long> changedWorksIds = WorksImportResult.changedWorksIds(results);
        if (!changedWorksIds.isEmpty()) {
            hashtagCacheHelper.evictGlobalMeta();
            worksIndexService.indexWorksBulk(changedWorksIds);
            worksAiIndexPublisher.upsert(changedWorksIds);
        }
        return results;
    }

    // 중복 작품 병합. 적재와 같은 잠금으로 동시에 돌지 않게 함
    public WorksMergeResult mergeWorks(Long keepWorksId, WorksMergeRequest request) {
        String token = worksImportLockHelper.tryLock().orElseThrow(() -> WorksImportInProgressException.EXCEPTION);
        long startedAt = System.currentTimeMillis();
        WorksMergeResult result;
        try {
            result = worksMergeService.merge(keepWorksId, request.dropWorksIds());
        } finally {
            worksImportLockHelper.unlock(token);
        }

        worksIndexService.indexWorks(keepWorksId);
        worksIndexService.deleteWorks(result.mergedWorksIds());
        worksAiIndexPublisher.publish(List.of(keepWorksId), result.mergedWorksIds());
        hashtagCacheHelper.evictGlobalMeta();
        if (result.onboardingPromoted()) onboardingWorksHelper.evictCache();

        log.atInfo()
                .addKeyValue("keepWorksId", keepWorksId)
                .addKeyValue("dropWorksIds", result.mergedWorksIds())
                .addKeyValue("moved", result.moved())
                .addKeyValue("removedDuplicates", result.removedDuplicates())
                .log(">>> [WorksMerge] 병합 완료 keepWorksId={}, dropWorksIds={}, moved={}, removedDuplicates={}, elapsedMs={}",
                        keepWorksId, result.mergedWorksIds(), result.moved(), result.removedDuplicates(),
                        System.currentTimeMillis() - startedAt);
        return result;
    }

    // 서비스 종료 · 못 찾는 작품 삭제. dryRun 이면 지울 데이터만 조회
    public WorksDeleteResult deleteWorks(WorksDeleteRequest request) {
        if (request.dryRun()) {
            return worksDeleteService.deleteAll(request.distinctWorksIds(), true);
        }

        String token = worksImportLockHelper.tryLock().orElseThrow(() -> WorksImportInProgressException.EXCEPTION);
        WorksDeleteResult result;
        try {
            result = worksDeleteService.deleteAll(request.distinctWorksIds(), false);
        } catch (RuntimeException e) {
            log.atWarn()
                    .addKeyValue("worksIds", request.distinctWorksIds())
                    .log(">>> [WorksDelete] 작품 삭제 실패, 전부 되돌림 worksIds={}, cause={}", request.distinctWorksIds(), e.getMessage());
            throw e;
        } finally {
            worksImportLockHelper.unlock(token);
        }

        List<Long> deletedWorksIds = result.deletedWorksIds();
        if (!deletedWorksIds.isEmpty()) {
            worksIndexService.deleteWorks(deletedWorksIds);
            worksAiIndexPublisher.delete(deletedWorksIds);
            hashtagCacheHelper.evictGlobalMeta();
        }
        if (result.onboardingDeleted()) onboardingWorksHelper.evictCache();

        result.works().forEach(works -> log.atInfo()
                .addKeyValue("worksId", works.worksId())
                .addKeyValue("status", works.status())
                .addKeyValue("worksName", works.worksName())
                .addKeyValue("deleted", works.deleted())
                .addKeyValue("blockedBy", works.blockedBy())
                .log(">>> [WorksDelete] 작품 삭제 worksId={}, status={}, worksName={}, deleted={}, blockedBy={}",
                        works.worksId(), works.status(), works.worksName(), works.deleted(), works.blockedBy()));
        return result;
    }

    // 작품명 정정. 적재가 옛 이름으로 같은 작품을 찾지 않게 같은 잠금 사용
    public WorksRenameResult renameWorks(Long worksId, WorksRenameRequest request) {
        String token = worksImportLockHelper.tryLock().orElseThrow(() -> WorksImportInProgressException.EXCEPTION);
        WorksRenameResult result;
        try {
            result = worksService.rename(worksId, request.currentName(), request.newName());
        } finally {
            worksImportLockHelper.unlock(token);
        }

        worksIndexService.indexWorks(worksId);
        worksAiIndexPublisher.upsert(List.of(worksId));

        log.atInfo()
                .addKeyValue("worksId", worksId)
                .addKeyValue("beforeName", result.beforeName())
                .addKeyValue("afterName", result.afterName())
                .log(">>> [WorksRename] 작품명 변경");
        return result;
    }

    // 작품 하나에서 해시태그 연결 끊기. 적재가 같은 태그를 다시 붙이지 않게 같은 잠금 사용
    public WorksHashtagRemoveResult removeWorksHashtags(Long worksId, WorksHashtagRemoveRequest request) {
        String token = worksImportLockHelper.tryLock().orElseThrow(() -> WorksImportInProgressException.EXCEPTION);
        WorksHashtagRemoveResult result;
        try {
            result = worksService.removeHashtags(worksId, request.normalizedNames());
        } finally {
            worksImportLockHelper.unlock(token);
        }

        if (!result.removed().isEmpty()) {
            hashtagCacheHelper.evictGlobalMeta();
            worksAiIndexPublisher.upsert(List.of(worksId));
        }

        log.atInfo()
                .addKeyValue("worksId", worksId)
                .addKeyValue("removed", result.removed())
                .addKeyValue("notFound", result.notFound())
                .log(">>> [WorksHashtag] 해시태그 제거");
        return result;
    }

    // 작품 하나에서 플랫폼 떼기. dryRun 이면 뗄 플랫폼만 조회, 적재가 같은 플랫폼을 다시 붙이지 않게 같은 잠금 사용
    public WorksPlatformRemoveResult removeWorksPlatforms(Long worksId, WorksPlatformRemoveRequest request) {
        if (request.dryRun()) {
            return worksService.removePlatforms(worksId, request.distinctPlatforms(), true);
        }

        String token = worksImportLockHelper.tryLock().orElseThrow(() -> WorksImportInProgressException.EXCEPTION);
        WorksPlatformRemoveResult result;
        try {
            result = worksService.removePlatforms(worksId, request.distinctPlatforms(), false);
        } finally {
            worksImportLockHelper.unlock(token);
        }

        if (!result.removed().isEmpty()) worksAiIndexPublisher.upsert(List.of(worksId));

        log.atInfo()
                .addKeyValue("worksId", worksId)
                .addKeyValue("removed", result.removed())
                .addKeyValue("notFound", result.notFound())
                .addKeyValue("remaining", result.remaining())
                .log(">>> [WorksPlatform] 플랫폼 떼기 worksId={}, removed={}, remaining={}", worksId, result.removed(), result.remaining());
        return result;
    }

    // 모든 작품에서 해시태그 연결 끊기. dryRun 이면 붙은 작품만 조회
    public HashtagRemoveResult removeHashtagsFromAllWorks(HashtagRemoveRequest request) {
        if (request.dryRun()) {
            return worksService.removeHashtagsFromAllWorks(request.normalizedNames(), true);
        }

        String token = worksImportLockHelper.tryLock().orElseThrow(() -> WorksImportInProgressException.EXCEPTION);
        HashtagRemoveResult result;
        try {
            result = worksService.removeHashtagsFromAllWorks(request.normalizedNames(), false);
        } finally {
            worksImportLockHelper.unlock(token);
        }

        hashtagCacheHelper.evictGlobalMeta();
        worksAiIndexPublisher.upsert(result.affected().stream().flatMap(affected -> affected.worksIds().stream()).toList());

        result.affected().forEach(affected -> log.atInfo()
                .addKeyValue("hashtag", affected.name())
                .addKeyValue("worksIds", affected.worksIds())
                .addKeyValue("count", affected.count())
                .log(">>> [WorksHashtag] 해시태그 일괄 제거"));
        return result;
    }

    // 작가 표기 보정용 작품별 작가 필드 조회
    public WorksArtistInfoPage getArtistInfos(Long afterWorksId, int size) {
        return worksService.getArtistInfos(afterWorksId, Math.min(Math.max(size, 1), 1000));
    }
}
