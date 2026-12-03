package com.storix.domain.domains.adultverification.service;

import com.storix.common.property.PortOneProperties;
import com.storix.domain.domains.adultverification.adaptor.AdultVerificationAdaptor;
import com.storix.domain.domains.adultverification.domain.AdultVerification;
import com.storix.domain.domains.adultverification.domain.AdultVerificationState;
import com.storix.domain.domains.adultverification.dto.AdultVerificationStatusInfo;
import com.storix.domain.domains.user.adaptor.UserAdaptor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("[성인인증] 테스터 인증 완료 처리")
class AdultVerificationTesterTest {

    private static final Long USER_ID = 9L;

    @Mock
    private AdultVerificationAdaptor adultVerificationAdaptor;
    @Mock
    private UserAdaptor userAdaptor;
    @Mock
    private PortOneProperties portOneProperties;

    @InjectMocks
    private AdultVerificationService adultVerificationService;

    @Test
    @DisplayName("인증 이력이 없으면 1년 뒤 만료되는 인증 완료 이력을 만들고, 상태 조회가 VERIFIED 가 된다")
    void createsVerifiedHistory() {
        when(adultVerificationAdaptor.findLatestSettled(USER_ID)).thenReturn(Optional.empty());

        AdultVerificationStatusInfo info = adultVerificationService.verifyForTester(USER_ID);

        ArgumentCaptor<AdultVerification> saved = ArgumentCaptor.forClass(AdultVerification.class);
        verify(adultVerificationAdaptor).save(saved.capture());
        AdultVerification verification = saved.getValue();
        assertThat(verification.getUserId()).isEqualTo(USER_ID);
        assertThat(verification.getIdentityVerificationId()).startsWith("tester-");
        assertThat(verification.getExpiresAt()).isEqualTo(LocalDate.now().plusYears(1));
        assertThat(info.state()).isEqualTo(AdultVerificationState.VERIFIED);

        when(adultVerificationAdaptor.findLatestSettled(USER_ID)).thenReturn(Optional.of(verification));
        assertThat(adultVerificationService.getStatus(USER_ID).state()).isEqualTo(AdultVerificationState.VERIFIED);
    }

    @Test
    @DisplayName("이미 유효한 인증이 있으면 새 이력을 만들지 않는다")
    void keepsActiveVerification() {
        AdultVerification active = AdultVerification.from(USER_ID, "identity-verification-test");
        active.verify(LocalDate.now().minusMonths(1).atStartOfDay(), LocalDate.now().plusMonths(11), "tx-1");
        when(adultVerificationAdaptor.findLatestSettled(USER_ID)).thenReturn(Optional.of(active));

        AdultVerificationStatusInfo info = adultVerificationService.verifyForTester(USER_ID);

        verify(adultVerificationAdaptor, never()).save(any());
        assertThat(info.state()).isEqualTo(AdultVerificationState.VERIFIED);
        assertThat(info.expiresAt()).isEqualTo(LocalDate.now().plusMonths(11));
    }
}
