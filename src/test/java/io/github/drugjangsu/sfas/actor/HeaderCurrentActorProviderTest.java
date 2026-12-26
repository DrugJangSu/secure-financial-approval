package io.github.drugjangsu.sfas.actor;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HeaderCurrentActorProviderTest {

    @Test
    void currentActorId_readsHeader() {
        // 준비: 헤더에 7이 적힌 가짜 요청
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Actor-Id", "7");
        HeaderCurrentActorProvider provider = new HeaderCurrentActorProvider(request);

        // 실행과 확인
        assertThat(provider.currentActorId()).isEqualTo(7L);
    }

    @Test
    void currentActorId_missingHeader_fails() {
        // 준비: 헤더를 넣지 않은 가짜 요청
        MockHttpServletRequest request = new MockHttpServletRequest();
        HeaderCurrentActorProvider provider = new HeaderCurrentActorProvider(request);

        // 실행과 확인
        assertThatThrownBy(() -> provider.currentActorId())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void currentActorId_notANumber_fails() {
        // 준비: 헤더에 숫자가 아닌 값이 적힌 가짜 요청
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Actor-Id", "abc");
        HeaderCurrentActorProvider provider = new HeaderCurrentActorProvider(request);

        // 실행과 확인
        assertThatThrownBy(() -> provider.currentActorId())
                .isInstanceOf(NumberFormatException.class);
    }
}