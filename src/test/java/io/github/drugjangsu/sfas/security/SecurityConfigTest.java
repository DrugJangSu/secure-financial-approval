package io.github.drugjangsu.sfas.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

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
        // 임시 헤더가 있어도 로그인하지 않았으면 막힌다. M4-4에서 401로 바꾼다
        mockMvc.perform(get("/api/requests/1")
                        .header("X-Actor-Id", "1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unknownPath_withoutLogin_isBlocked() throws Exception {
        // 명단에 없는 주소는 막힌다 (기본 거부). M4-4에서 401로 바꾼다
        mockMvc.perform(get("/api/no-such-path"))
                .andExpect(status().isForbidden());
    }

    @Test
    void signupAndLogin_withoutLogin_areNotBlocked() throws Exception {
        // 가입: 문을 지나 창구까지 갔고, 신청서(본문)가 없어서 400이다
        mockMvc.perform(post("/api/auth/signup"))
                .andExpect(status().isBadRequest());
        // 로그인: 문은 열려 있지만 API가 아직 없어서 404다. M4-3에서 바뀐다
        mockMvc.perform(post("/api/auth/login"))
                .andExpect(status().isNotFound());
    }
}