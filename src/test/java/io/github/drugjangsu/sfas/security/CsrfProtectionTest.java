package io.github.drugjangsu.sfas.security;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CsrfProtectionTest {

    @Autowired
    MockMvc mockMvc;

    // 도우미: 주어진 세션(번호표)으로 토큰을 받아 온다
    private String issueToken(MockHttpSession session) throws Exception {
        String body = mockMvc.perform(get("/api/auth/csrf").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName").value("X-CSRF-TOKEN"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    @Test
    void post_withIssuedToken_passes() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String issued = issueToken(session);

        // 토큰 검사를 지나 창구까지 갔고, 신청서(본문)가 없어서 400이다
        mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .header("X-CSRF-TOKEN", issued))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void post_withTokenOfAnotherSession_returns403() throws Exception {
        // 공격자도 자기 세션으로는 토큰을 받을 수 있다
        String issuedToAttacker = issueToken(new MockHttpSession());

        // 피해자의 세션에는 피해자의 토큰이 따로 있다
        MockHttpSession victimSession = new MockHttpSession();
        issueToken(victimSession);

        // 공격자의 토큰은 피해자의 세션에서 통하지 않는다
        mockMvc.perform(post("/api/auth/login")
                        .session(victimSession)
                        .header("X-CSRF-TOKEN", issuedToAttacker))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
    }
}