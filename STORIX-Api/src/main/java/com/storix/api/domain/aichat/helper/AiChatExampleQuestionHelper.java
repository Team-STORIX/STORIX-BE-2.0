package com.storix.api.domain.aichat.helper;

import com.storix.domain.domains.preference.dto.GenreScoreInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

public final class AiChatExampleQuestionHelper {

    // 기획 확정 순서. 앞 2개 자리는 개인 최애 장르 · 선호 해시태그 1위
    public static final List<String> COMMON_QUESTIONS = List.of(
            "능력여주물 웹소", "괴담물 작품", "금발여주 작품 찾아줘", "회귀물 추천 좀",
            "혐관로맨스 웹소", "먼치킨물 찾아줘", "힐링육아물 신작", "아이돌물 웹소");

    private static final Pattern CHIP_TAG = Pattern.compile("^[가-힣]{2,8}$");
    private static final Set<String> ADULT_TAGS = Set.of("고수위", "자극적인", "절륜남", "절륜공", "절륜수", "절륜녀", "하드코어");
    private static final String TASTE_SUFFIX = "물$";

    private AiChatExampleQuestionHelper() {
    }

    // 개인 최애 장르 → 선호 해시태그 1위 → 공통 순. 개인 데이터가 없으면 그 자리는 건너뜀
    public static List<String> build(List<GenreScoreInfo> genreScores, List<String> favoriteTags, boolean adultAllowed) {
        List<String> questions = new ArrayList<>();
        genreScores.stream()
                .filter(score -> score.score() != null && score.score() > 0)
                .findFirst()
                .ifPresent(top -> questions.add(top.genre() + " 추천해줘"));

        String topTag = favoriteTags.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(tag -> CHIP_TAG.matcher(tag).matches() && (adultAllowed || !ADULT_TAGS.contains(tag)))
                .findFirst()
                .orElse(null);
        if (topTag != null) {
            questions.add(topTag + " 작품 알려줘");
        }

        // 선호 해시태그와 같은 취향의 공통 질문은 뺌 ('회귀' · '회귀물')
        String tagStem = topTag == null ? null : topTag.replaceFirst(TASTE_SUFFIX, "");
        COMMON_QUESTIONS.stream()
                .filter(question -> tagStem == null || !question.split(" ")[0].replaceFirst(TASTE_SUFFIX, "").equals(tagStem))
                .forEach(questions::add);
        return questions;
    }
}
