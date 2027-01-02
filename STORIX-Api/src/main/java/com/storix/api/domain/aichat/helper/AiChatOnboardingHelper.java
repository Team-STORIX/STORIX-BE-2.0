package com.storix.api.domain.aichat.helper;

import com.storix.api.domain.aichat.controller.dto.AiChatOnboardingCondition;
import com.storix.api.domain.aichat.controller.dto.AiChatOnboardingOption;
import com.storix.api.domain.aichat.controller.dto.AiChatOnboardingStep;
import com.storix.domain.domains.aichat.domain.AiChatMessageRole;
import com.storix.domain.domains.aichat.dto.AiChatOnboardingLine;
import com.storix.domain.domains.aichat.exception.AiChatInvalidOnboardingVersionException;
import com.storix.domain.domains.works.domain.WorksType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// 문구는 Figma STORIX-2.0 mid-fi > ai 작품 검색 튜토리얼 화면 그대로
public final class AiChatOnboardingHelper {

    // 멘트를 크게 바꾸면 올림. 본 버전이 낮은 사용자에게 온보딩 다시 노출
    public static final int VERSION = 3;

    public static final List<String> EXAMPLE_QUESTIONS = List.of(
            "주인공 둘이 몸이 바뀌는 궁중 웹툰 뭐였지?",
            "소꿉친구가 라이벌로 다시 만나는 웹툰 있어?",
            "무서운데 중간중간 웃긴 판타지 웹소설 추천해 줘"
    );

    private static final String ADULT_ON_REPLY = "알았다삐- 앞으로 19금 작품도 포함해서 추천하겠다삐-";
    private static final String ADULT_OFF_REPLY = "알았다삐- 앞으로 19금 작품은 제외하고 추천하겠다삐-";

    private AiChatOnboardingHelper() {
    }

    public static void requireCurrentVersion(int version) {
        if (version != VERSION) {
            throw AiChatInvalidOnboardingVersionException.EXCEPTION;
        }
    }

    // 설정으로 정해지는 답(작품 유형 · 19금)만 사용자 말풍선과 토리 답으로 남긴다. 첫인사 · 안내 단계는 토리 말풍선만
    public static List<AiChatOnboardingLine> transcript(boolean adultEnabled, Collection<WorksType> worksTypes) {
        Map<String, String> answers = Map.of(
                "WORKS_TYPE", worksTypes.size() == 1 ? worksTypes.iterator().next().name() : "ANY",
                "ADULT", String.valueOf(adultEnabled));

        List<AiChatOnboardingLine> lines = new ArrayList<>();
        boolean joinNext = false;
        for (AiChatOnboardingStep step : steps(true)) {
            if (step.message() != null && joinNext) {
                AiChatOnboardingLine last = lines.remove(lines.size() - 1);
                lines.add(new AiChatOnboardingLine(AiChatMessageRole.CHATBOT, last.content() + "\n" + step.message()));
            } else if (step.message() != null) {
                lines.add(new AiChatOnboardingLine(AiChatMessageRole.CHATBOT, step.message()));
            }
            joinNext = false;

            Optional<AiChatOnboardingOption> chosen = step.options().stream()
                    .filter(option -> option.value().equals(answers.get(step.step())))
                    .findFirst();
            if (chosen.isPresent()) {
                lines.add(new AiChatOnboardingLine(AiChatMessageRole.USER, chosen.get().label()));
                lines.add(new AiChatOnboardingLine(AiChatMessageRole.CHATBOT, chosen.get().reply()));
                joinNext = chosen.get().imageKey() == null;
            }
        }
        return lines;
    }

    public static List<AiChatOnboardingStep> steps(boolean adultVerified) {
        List<AiChatOnboardingStep> steps = new ArrayList<>();
        steps.add(AiChatOnboardingStep.select("GREETING",
                "안녕하다삐 나는 드넓은 픽셀 우주를 탐험하는 토리(TORI)라고 한다삐- 앞으로 당신들의 작품 탐색을 도와주겠다삐-!",
                List.of(AiChatOnboardingOption.of("HELLO", "반가워, 토리"),
                        AiChatOnboardingOption.of("NICE_TO_MEET", "앞으로 잘 부탁해"))));
        steps.add(AiChatOnboardingStep.select("WORKS_TYPE",
                "나도 잘 부탁한다삐!! 나와 함께 하기전 당신이 좋아하는 유형의 콘텐츠를 알고 싶다삐--\n\n"
                        + "기본적으로 어떤 유형의 작품을 추천할까삐?\n얘기해주면 더 정확한 답변을 해줄 수 있다삐!",
                List.of(AiChatOnboardingOption.withReply("WEBTOON", "웹툰", "좋다삐- 앞으로 웹툰 위주로 추천하겠다삐-"),
                        AiChatOnboardingOption.withReply("WEBNOVEL", "웹소설", "좋다삐- 앞으로 웹소설 위주로 추천하겠다삐-"),
                        AiChatOnboardingOption.withReply("ANY", "둘 다 좋아요", "웹툰과 웹소설 모두 다양하게 추천하겠다삐-"))));
        steps.add(AiChatOnboardingStep.select("WORKS_TYPE_GUIDE",
                "위의 설정 톱니바퀴에서 추천 작품 유형을 언제든지 바꿀 수 있다삐!",
                List.of(AiChatOnboardingOption.withReply("UNDERSTOOD", "응, 이해했어", "꽤나 똑똑하다삐-!"),
                        AiChatOnboardingOption.withImage("NOT_SURE", "잘 모르겠어",
                                "다시 설명해주겠다삐- 아래 이미지처럼 설정 > 추천 작품 유형에서 언제든지 바꿀 수 있다삐!",
                                "WORKS_TYPE_SETTING"))));
        steps.add(AiChatOnboardingStep.select("ADULT",
                "다음으로, 19금 작품 추천을 원하나삐?",
                List.of(AiChatOnboardingOption.withReply("true", "응, 추천해줘",
                                adultVerified ? ADULT_ON_REPLY : "19금 작품 추천을 받으려면 성인 인증이 필요하다삐-"),
                        AiChatOnboardingOption.withReply("false", "아니, 추천받지 않을래", ADULT_OFF_REPLY))));
        if (!adultVerified) {
            steps.add(AiChatOnboardingStep.selectIf("ADULT_VERIFICATION",
                    new AiChatOnboardingCondition("ADULT", "true"),
                    List.of(AiChatOnboardingOption.adultVerification("VERIFY", "성인인증 하러가기",
                                    "인증이 무사히 완료되었다삐- 앞으로 19금 작품도 포함해서 추천하겠다삐-"),
                            AiChatOnboardingOption.withReply("SKIP", "19금 작품은 제외해줘", ADULT_OFF_REPLY))));
        }
        steps.add(AiChatOnboardingStep.select("ADULT_GUIDE",
                "위의 설정 > 19금 작품 추천에서 언제든지 설정을 바꿀 수 있다삐!",
                List.of(AiChatOnboardingOption.of("UNDERSTOOD", "응, 이해했어"),
                        AiChatOnboardingOption.withImage("NOT_SURE", "잘 모르겠어",
                                "다시 한 번 설명해줄게삐 아래 이미지처럼 설정>19금 작품 설정>ON/OFF를 통해 언제든지 설정을 바꿀 수 있다삐!",
                                "ADULT_SETTING"))));
        steps.add(AiChatOnboardingStep.message("DONE",
                "앞으로 잘 부탁한다삐- 찾고 싶은 작품이 있다면 언제든 물어봐도 좋다삐-"));
        return steps;
    }
}
