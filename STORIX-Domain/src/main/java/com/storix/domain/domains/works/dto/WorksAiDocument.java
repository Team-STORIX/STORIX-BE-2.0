package com.storix.domain.domains.works.dto;

import com.storix.domain.domains.hashtag.domain.Hashtag;
import com.storix.domain.domains.works.domain.AdultContentPolicy;
import com.storix.domain.domains.works.domain.Works;
import com.storix.domain.domains.works.domain.WorksPlatform;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public record WorksAiDocument(

        Long workId,

        String title,

        List<String> nicknames,

        List<String> authors,

        String description,

        List<String> tags,

        List<String> genres,

        String workType,

        List<String> platforms,

        boolean adult
) {
    public static WorksAiDocument of(Works works, List<String> nicknames) {
        // 표지 일러스트는 작가에서 뺌
        List<String> authors = Stream.of(works.getOriginalAuthor(), works.getAuthor(), works.getArtistName())
                .filter(Objects::nonNull)
                .flatMap(names -> Arrays.stream(names.split(",")))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .distinct()
                .toList();

        return new WorksAiDocument(
                works.getId(),
                works.getWorksName(),
                nicknames,
                authors,
                works.getDescription(),
                works.getHashtags().stream().map(Hashtag::getName).sorted().toList(),
                works.getGenre() == null ? List.of() : List.of(works.getGenre().name()),
                works.getWorksType() == null ? null : works.getWorksType().name(),
                works.getPlatforms().stream()
                        .map(WorksPlatform::getPlatform)
                        .filter(Objects::nonNull)
                        .sorted()
                        .map(Enum::name)
                        .toList(),
                AdultContentPolicy.isAdultOnly(works.getAgeClassification())
        );
    }
}
