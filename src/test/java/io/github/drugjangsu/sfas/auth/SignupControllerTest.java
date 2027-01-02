package io.github.drugjangsu.sfas.auth;

import io.github.drugjangsu.sfas.user.Role;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SignupControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void signup_returns201AndSavesPasswordAsHash() throws Exception {
        // 실행과 확인: 가입하면 201이고, 응답에 비밀번호가 없다
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "newuser1", "password": "YOUR_TEST_PASSWORD", "displayName": "새사용자1"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("newuser1"))
                .andExpect(jsonPath("$.displayName").value("새사용자1"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // 확인: 원문이 아니라 해시가 저장됐고, 원문과 대조하면 맞는다
        User saved = userRepository.findByUsername("newuser1").orElseThrow();
        assertThat(saved.getPasswordHash()).isNotEqualTo("YOUR_TEST_PASSWORD");
        assertThat(passwordEncoder.matches("YOUR_TEST_PASSWORD", saved.getPasswordHash())).isTrue();
    }

    @Test
    void signup_ignoresRolesInBody() throws Exception {
        // 실행: 본문에 승인자 역할을 몰래 넣어 가입한다
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "newuser1", "password": "YOUR_TEST_PASSWORD", "displayName": "새사용자1", "roles": ["APPROVER"]}
                                """))
                .andExpect(status().isCreated());

        // 확인: 그래도 REQUESTER뿐이다 (D5)
        User saved = userRepository.findByUsername("newuser1").orElseThrow();
        assertThat(saved.getRoles()).containsExactly(Role.REQUESTER);
    }
}