package com.storix.domain.domains.aichat.dto;

import com.storix.domain.domains.aichat.domain.AiChatSetting;
import com.storix.domain.domains.works.domain.WorksType;

import java.util.Set;

public record AiChatSettingInfo(

        boolean adultEnabled,

        Set<WorksType> worksTypes,

        Integer onboardingVersion,

        Long preferredWorksId
) {
    public static AiChatSettingInfo from(AiChatSetting setting) {
        return new AiChatSettingInfo(setting.isAdultEnabled(), Set.copyOf(setting.getWorksTypes()),
                setting.getOnboardingVersion(), setting.getPreferredWorksId());
    }

    public boolean hasSeenOnboarding(int currentVersion) {
        return onboardingVersion != null && onboardingVersion >= currentVersion;
    }
}
