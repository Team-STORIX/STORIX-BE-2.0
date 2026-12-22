package com.storix.domain.domains.works.service;

import com.storix.domain.domains.works.exception.UnknownWorksException;
import com.storix.domain.domains.works.dto.LibraryWorksInfo;
import com.storix.domain.domains.works.dto.WorksHeaderInfo;
import com.storix.domain.domains.topicroom.adaptor.TopicRoomAdaptor;
import com.storix.domain.domains.plus.adaptor.ReviewAdaptor;
import com.storix.domain.domains.adultverification.adaptor.AdultVerificationAdaptor;
import com.storix.domain.domains.hashtag.adaptor.HashtagAdaptor;
import com.storix.domain.domains.works.adaptor.WorksAdaptor;
import com.storix.domain.domains.works.domain.AdultContentPolicy;
import com.storix.domain.domains.works.domain.Platform;
import com.storix.domain.domains.works.domain.Works;
import com.storix.domain.domains.works.domain.WorksPlatform;
import com.storix.domain.domains.works.dto.HashtagRemoveResult;
import com.storix.domain.domains.works.dto.WorksArtistInfoPage;
import com.storix.domain.domains.works.dto.WorksDetailResponseDto;
import com.storix.domain.domains.works.dto.WorksHashtagRemoveResult;
import com.storix.domain.domains.works.dto.WorksPlatformRemoveResult;
import com.storix.domain.domains.works.dto.WorksRenameResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorksService {

    private final TopicRoomAdaptor topicRoomAdaptor;
    private final WorksAdaptor worksAdaptor;
    private final HashtagAdaptor hashtagAdaptor;
    private final AdultVerificationAdaptor adultVerificationAdaptor;

    private final ReviewAdaptor reviewAdaptor;

    @Transactional(readOnly = true)
    public WorksHeaderInfo getWorksHeader(Long userId, Long worksId) {
        LibraryWorksInfo works = worksAdaptor.getLibraryWorksInfo(List.of(worksId)).stream()
                .findFirst()
                .orElseThrow(() -> UnknownWorksException.EXCEPTION);
        boolean excludeAdult = AdultContentPolicy.isAdultOnly(works.ageClassification())
                && adultVerificationAdaptor.excludeAdultFor(userId);
        return WorksHeaderInfo.of(works, excludeAdult);
    }

    @Transactional(readOnly = true)
    public WorksDetailResponseDto getWorksDetail(Long userId, Long worksId) {

        Works works = worksAdaptor.findByIdWithHashtags(worksId);

        if (works.getWorksType() == null || works.getGenre() == null || works.getAgeClassification() == null) {
            log.atWarn()
                    .addKeyValue("worksId", worksId)
                    .addKeyValue("worksTypeMissing", works.getWorksType() == null)
                    .addKeyValue("genreMissing", works.getGenre() == null)
                    .addKeyValue("ageClassificationMissing", works.getAgeClassification() == null)
                    .log(">>> [Works] enum 컬럼 값 없음");
        }

        // 18세 이용가 작품인지 확인
        AdultContentPolicy.check(
                works.getAgeClassification(),
                () -> !adultVerificationAdaptor.excludeAdultFor(userId)
        );

        long reviewCount = reviewAdaptor.getReviewCount(worksId);
        boolean hasTopicRoom = topicRoomAdaptor.existsByWorksId(worksId);

        return WorksDetailResponseDto.from(works, reviewCount, hasTopicRoom);
    }

    @Transactional
    public WorksRenameResult rename(Long worksId, String currentName, String newName) {
        Works works = worksAdaptor.findById(worksId);
        works.rename(currentName, newName);
        return new WorksRenameResult(worksId, currentName, newName);
    }

    @Transactional
    public WorksHashtagRemoveResult removeHashtags(Long worksId, List<String> names) {
        Works works = worksAdaptor.findByIdWithHashtags(worksId);
        return WorksHashtagRemoveResult.of(worksId, names, works.removeHashtags(names));
    }

    @Transactional
    public WorksPlatformRemoveResult removePlatforms(Long worksId, List<Platform> platforms, boolean dryRun) {
        Works works = worksAdaptor.findById(worksId);
        Set<WorksPlatform> before = works.getPlatforms();
        return WorksPlatformRemoveResult.of(worksId, dryRun, platforms, before, works.removePlatforms(platforms, dryRun));
    }

    @Transactional
    public HashtagRemoveResult removeHashtagsFromAllWorks(List<String> names, boolean dryRun) {
        Map<String, List<Long>> worksIdsByName = hashtagAdaptor.findWorksIdsByNames(names);
        if (!dryRun) {
            worksIdsByName.values().stream()
                    .flatMap(List::stream)
                    .distinct()
                    .forEach(worksId -> worksAdaptor.findByIdWithHashtags(worksId).removeHashtags(names));
        }
        return HashtagRemoveResult.of(dryRun, names, worksIdsByName);
    }

    @Transactional(readOnly = true)
    public WorksArtistInfoPage getArtistInfos(Long afterWorksId, int size) {
        return WorksArtistInfoPage.of(worksAdaptor.findArtistInfosAfter(afterWorksId, size), size);
    }
}
