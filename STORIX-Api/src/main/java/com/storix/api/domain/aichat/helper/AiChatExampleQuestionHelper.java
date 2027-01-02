package com.storix.api.domain.aichat.helper;

import com.storix.domain.domains.hashtag.dto.HashtagRecommendResponseDto;
import com.storix.domain.domains.preference.dto.GenreScoreInfo;
import com.storix.domain.domains.works.domain.WorksType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class AiChatExampleQuestionHelper {

    // FE 가 2줄에 들어가는 만큼(최대 5개)만 그려 여유분 포함
    public static final int MAX_SIZE = 8;
    public static final int FAVORITE_TAG_SIZE = 5;
    private static final int GENRE_SIZE = 3;

    // Figma 기본 대화창 예시 질문. 모자라면 뒤에 채움
    public static final List<String> DEFAULT_QUESTIONS = List.of(
            "로판 추천해줘", "회귀물 추천해줘", "힐링 작품 추천", "능력여주물 웹소", "괴담물 추천해줘",
            "무협 추천해줘", "먼치킨 작품 추천", "학원물 추천해줘");

    private static final Pattern CHIP_TAG = Pattern.compile("^[가-힣]{2,6}$");
    private static final Set<String> NOT_A_TASTE = Set.of("단편", "장편", "정통", "완결", "연재", "독점", "무료", "현대", "서양");
    private static final Set<String> ADULT_TAGS = Set.of("고수위", "자극적인", "절륜남", "절륜공", "절륜수", "절륜녀", "하드코어");

    private AiChatExampleQuestionHelper() {
    }

    // 태그는 프로필 선호 해시태그 → 취향 탐색 추천 순. 장르 1 · 태그 2 번갈아 배치
    public static List<String> build(List<GenreScoreInfo> genreScores, List<String> favoriteTags,
                                     List<HashtagRecommendResponseDto> recommendedTags,
                                     Collection<WorksType> worksTypes, boolean adultAllowed) {
        String typeWord = worksTypes.size() != 1 ? null
                : worksTypes.contains(WorksType.WEBTOON) ? "웹툰"
                : worksTypes.contains(WorksType.WEBNOVEL) ? "웹소" : null;

        List<String> genreNames = genreScores.stream()
                .filter(score -> score.score() != null && score.score() > 0)
                .map(GenreScoreInfo::genre)
                .limit(GENRE_SIZE)
                .toList();
        List<String> genreQuestions = genreNames.stream()
                .map(genre -> typeWord == null ? genre + " 추천해줘" : genre + " " + typeWord + " 추천해줘")
                .toList();

        Set<String> seenStems = new HashSet<>(genreNames);
        List<String> tagQuestions = new ArrayList<>();
        List<String> tagNames = Stream.concat(favoriteTags.stream(), recommendedTags.stream().map(HashtagRecommendResponseDto::name))
                .filter(Objects::nonNull)
                .map(String::trim)
                .toList();
        for (String name : tagNames) {
            if (!CHIP_TAG.matcher(name).matches() || NOT_A_TASTE.contains(name)
                    || (!adultAllowed && ADULT_TAGS.contains(name))) {
                continue;
            }
            if (!seenStems.add(stem(name))) {
                continue;
            }
            // 인물 태그(다정남 · 능력녀 · 집착공 · 상처수)는 '나오는 작품'
            boolean character = name.length() >= 3 && "남녀공수".indexOf(name.charAt(name.length() - 1)) >= 0;
            tagQuestions.add(name.endsWith("물") ? name + " 추천해줘"
                    : character ? name + " 나오는 작품"
                    : name + " 작품 추천");
        }

        Set<String> questions = new LinkedHashSet<>();
        int tagIndex = 0;
        for (int genreIndex = 0; genreIndex < genreQuestions.size() || tagIndex < tagQuestions.size(); genreIndex++) {
            if (genreIndex < genreQuestions.size()) {
                questions.add(genreQuestions.get(genreIndex));
            }
            for (int i = 0; i < 2 && tagIndex < tagQuestions.size(); i++) {
                questions.add(tagQuestions.get(tagIndex++));
            }
        }
        DEFAULT_QUESTIONS.stream()
                .filter(question -> seenStems.add(stem(question.split(" ")[0])))
                .forEach(questions::add);
        return questions.stream().limit(MAX_SIZE).toList();
    }

    // '회귀' 와 '회귀물' 은 같은 취향
    private static String stem(String word) {
        return word.endsWith("물") && word.length() > 2 ? word.substring(0, word.length() - 1) : word;
    }
}
