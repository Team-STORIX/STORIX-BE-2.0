package com.storix.domain.domains.library.adaptor;

import com.storix.domain.domains.library.domain.LibraryFilter;
import com.storix.domain.domains.library.domain.LibrarySortType;
import com.storix.domain.domains.library.dto.LibraryWorksRow;
import com.storix.domain.domains.library.repository.LibraryWorksQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LibraryAdaptor {

    private final LibraryWorksQueryRepository libraryWorksQueryRepository;

    // 한 개 더 읽어 다음 페이지가 있는지 본다
    public Slice<LibraryWorksRow> findPage(Long userId, LibraryFilter filter, LibrarySortType sort, Pageable pageable) {
        int size = pageable.getPageSize();
        List<LibraryWorksRow> rows = libraryWorksQueryRepository.findPage(userId, filter, sort, pageable.getOffset(), size + 1);
        boolean hasNext = rows.size() > size;
        return new SliceImpl<>(hasNext ? rows.subList(0, size) : rows, pageable, hasNext);
    }

    public List<LibraryWorksRow> findAll(Long userId) {
        return libraryWorksQueryRepository.findAll(userId);
    }

    public int countAll(Long userId) {
        return libraryWorksQueryRepository.countAll(userId);
    }
}
