package com.storix.domain.domains.search.service;

import com.storix.domain.domains.works.adaptor.WorksAdaptor;
import com.storix.domain.domains.works.dto.WorksAiDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WorksAiDocumentService {

    private final WorksAdaptor worksAdaptor;

    // 그새 지워진 작품은 빠진다
    @Transactional(readOnly = true)
    public List<WorksAiDocument> findDocuments(List<Long> worksIds) {
        Map<Long, List<String>> nicknames = worksAdaptor.loadNicknamesByWorksIds(worksIds);
        return worksAdaptor.findWorksWithPlatformsAndHashtags(worksIds).stream()
                .map(works -> WorksAiDocument.of(works, nicknames.getOrDefault(works.getId(), List.of())))
                .toList();
    }
}
