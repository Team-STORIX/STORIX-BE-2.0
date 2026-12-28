package com.storix.api.domain.aichat.helper;

import com.storix.domain.domains.user.domain.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class AiChatDebugHelper {

    private static final Set<String> DEBUG_PROFILES = Set.of("local", "dev");

    private final boolean debugProfile;

    public AiChatDebugHelper(@Value("${spring.profiles.active}") String profile) {
        this.debugProfile = DEBUG_PROFILES.contains(profile);
    }

    // 평가용 works debug 칸. dev · local 의 테스터만
    public boolean enabledFor(Role role) {
        return debugProfile && role == Role.TESTER;
    }

    // 카드의 작품 찾은 단서. 분석용이라 테스터만, prod 테스터도 본다
    public boolean showsClues(Role role) {
        return role == Role.TESTER;
    }
}
