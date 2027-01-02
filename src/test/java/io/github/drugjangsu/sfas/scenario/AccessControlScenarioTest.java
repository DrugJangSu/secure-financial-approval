package io.github.drugjangsu.sfas.scenario;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// PLAN 1.5의 필수 보안 시나리오. 번호는 PLAN과 같다
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccessControlScenarioTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void s02_noLogin_protectedApi_returns401() throws Exception {
        mockMvc.perform(get("/api/requests/mine"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.message").value("로그인이 필요합니다"));
    }
}