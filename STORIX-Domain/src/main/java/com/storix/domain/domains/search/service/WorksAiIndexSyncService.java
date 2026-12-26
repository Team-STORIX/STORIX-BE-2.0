package com.storix.domain.domains.search.service;

import com.storix.domain.domains.works.adaptor.WorksAdaptor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorksAiIndexSyncService {

    private final WorksAdaptor worksAdaptor;

    @Transactional(readOnly = true)
    public List<Long> findAllWorksIds() {
        return worksAdaptor.findAllIds();
    }
}
