package io.github.drugjangsu.sfas.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void requestApi_withoutLogin_isBlocked() throws Exception {
        // 임시 헤더가 있어도 로그인하지 않았으면 막힌다
        mockMvc.perform(get("/api/requests/1")
                        .header("X-Actor-Id", "1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unknownPath_withoutLogin_isBlocked() throws Exception {
        // 명단에 없는 주소는 막힌다 (기본 거부)
        mockMvc.perform(get("/api/no-such-path"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void signupAndLogin_withoutLogin_areNotBlocked() throws Exception {
        // 문을 지나 창구까지 갔고, 신청서(본문)가 없어서 400이다. 막혔다면 401이다
        mockMvc.perform(post("/api/auth/signup"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/auth/login"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void defaultLogoutUrl_isBlocked() throws Exception {
        // 스프링이 기본으로 열어 두는 주소. 명단에 없으니 막혀야 한다
        mockMvc.perform(get("/logout"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/logout"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedApi_withoutLogin_createsNoSession() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/requests/mine"))
                .andExpect(status().isUnauthorized())
                .andReturn();

        // 로그인하지 않은 호출에는 보관함을 만들지 않는다
        assertThat(result.getRequest().getSession(false)).isNull();
    }
}