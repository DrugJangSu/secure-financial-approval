package io.github.drugjangsu.sfas.auth;

import io.github.drugjangsu.sfas.user.Role;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ExtendWith(OutputCaptureExtension.class)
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
        mockMvc.perform(post("/api/auth/signup").with(csrf())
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
        mockMvc.perform(post("/api/auth/signup").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "newuser1", "password": "YOUR_TEST_PASSWORD", "displayName": "새사용자1", "roles": ["APPROVER"]}
                                """))
                .andExpect(status().isCreated());

        // 확인: 그래도 REQUESTER뿐이다 (D5)
        User saved = userRepository.findByUsername("newuser1").orElseThrow();
        assertThat(saved.getRoles()).containsExactly(Role.REQUESTER);
    }

    // 아래 테스트들이 함께 쓰는 도우미: 세 값으로 가입 요청을 보낸다
    private ResultActions signup(String username, String password, String displayName) throws Exception {
        String json = """
                {"username": "USERNAME", "password": "YOUR_PASSWORD", "displayName": "DISPLAY_NAME"}
                """
                .replace("USERNAME", username)
                .replace("YOUR_PASSWORD", password)
                .replace("DISPLAY_NAME", displayName);
        return mockMvc.perform(post("/api/auth/signup").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void signup_password7Chars_returns400() throws Exception {
        signup("newuser1", "YOUR_PW", "새사용자1")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        assertThat(userRepository.findByUsername("newuser1")).isEmpty();
    }

    @Test
    void signup_password8Chars_returns201() throws Exception {
        signup("newuser1", "YOUR_PW8", "새사용자1")
                .andExpect(status().isCreated());
    }

    @Test
    void signup_passwordMissing_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/signup").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "newuser1", "displayName": "새사용자1"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void signup_password72Bytes_returns201() throws Exception {
        // 한글 24자 = 72바이트
        signup("newuser1", "가".repeat(24), "새사용자1")
                .andExpect(status().isCreated());
    }

    @Test
    void signup_password75Bytes_returns400() throws Exception {
        // 한글 25자 = 75바이트. 글자 수만 보면 놓친다
        signup("newuser1", "가".repeat(25), "새사용자1")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        assertThat(userRepository.findByUsername("newuser1")).isEmpty();
    }

    @Test
    void signup_usernameLooksLikeEmail_returns400() throws Exception {
        signup("user@example.com", "YOUR_TEST_PASSWORD", "새사용자1")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void signup_usernameUppercase_returns400() throws Exception {
        signup("NewUser1", "YOUR_TEST_PASSWORD", "새사용자1")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void signup_blankDisplayName_returns400() throws Exception {
        signup("newuser1", "YOUR_TEST_PASSWORD", "   ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }
    @Test
    void signup_rejectedPassword_isNotLogged(CapturedOutput output) throws Exception {
        // 규칙에 걸린 비밀번호의 원문이 로그에 남으면 안 된다
        signup("newuser1", "YOUR_PW", "새사용자1")
                .andExpect(status().isBadRequest());

        assertThat(output).doesNotContain("YOUR_PW");
    }

    @Test
    void signup_brokenJson_doesNotLogPassword(CapturedOutput output) throws Exception {
        // 비밀번호를 따옴표로 감싸지 않아 JSON이 깨진 경우
        mockMvc.perform(post("/api/auth/signup").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "newuser1", "password": YOUR_PW }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));

        assertThat(output).doesNotContain("YOUR_PW");
    }

    @Test
    void signup_duplicateUsername_returns409() throws Exception {
        // 준비: 같은 로그인 ID로 먼저 가입한 사람이 있다
        signup("newuser1", "YOUR_TEST_PASSWORD", "새사용자1")
                .andExpect(status().isCreated());

        // 실행과 확인: 같은 ID로 또 가입하면 409다
        signup("newuser1", "YOUR_TEST_PASSWORD", "다른사람")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_USERNAME"));
    }
}