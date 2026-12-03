package com.storix.api.domain.adultverification.controller;

import com.storix.api.domain.adultverification.usecase.AdultVerificationTestUseCase;
import com.storix.domain.domains.adultverification.dto.AdultVerificationStatusInfo;
import com.storix.domain.domains.adultverification.service.AdultVerificationService;
import com.storix.domain.domains.user.adaptor.AuthUserDetails;
import com.storix.domain.domains.user.domain.Role;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("[성인인증] 테스터 API 는 로그인한 본인만 바꾼다")
class AdultVerificationTestControllerTest {

    private static final Long ME = 7L;
    private static final Long OTHER = 99L;

    private final AdultVerificationService adultVerificationService = mock(AdultVerificationService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AdultVerificationTestController controller =
                new AdultVerificationTestController(new AdultVerificationTestUseCase(adultVerificationService));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
        AuthUserDetails me = new AuthUserDetails(ME, Role.TESTER);
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(me, null, me.getAuthorities()));
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("reset 은 본문에 다른 userId 를 넣어도 본인 이력만 지운다")
    void resetIgnoresBodyUserId() throws Exception {
        mockMvc.perform(post("/api/v1/adult-verifications/tester/reset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\": " + OTHER + "}"))
                .andExpect(status().isOk());

        verify(adultVerificationService).deleteHistory(ME);
        verify(adultVerificationService, never()).deleteHistory(OTHER);
    }

    @Test
    @DisplayName("reset 은 본문 없이도 된다")
    void resetWithoutBody() throws Exception {
        mockMvc.perform(post("/api/v1/adult-verifications/tester/reset"))
                .andExpect(status().isOk());

        verify(adultVerificationService).deleteHistory(ME);
    }

    @Test
    @DisplayName("verify 는 본문 없이 본인을 인증 완료로 만든다")
    void verifySelf() throws Exception {
        given(adultVerificationService.verifyForTester(anyLong()))
                .willReturn(AdultVerificationStatusInfo.verified(LocalDateTime.now(), LocalDate.now().plusYears(1)));

        mockMvc.perform(post("/api/v1/adult-verifications/tester/verify"))
                .andExpect(status().isOk());

        verify(adultVerificationService).verifyForTester(ME);
    }
}
