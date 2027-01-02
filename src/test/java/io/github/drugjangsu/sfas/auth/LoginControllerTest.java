package io.github.drugjangsu.sfas.auth;

import com.jayway.jsonpath.JsonPath;
import io.github.drugjangsu.sfas.user.Role;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class LoginControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    User savedUser;

    // 테스트마다 먼저 실행된다: 가입을 마친 사용자 한 명
    @BeforeEach
    void saveUser() {
        User user = new User("newuser1", passwordEncoder.encode("YOUR_TEST_PASSWORD"), "새사용자1");
        user.addRole(Role.REQUESTER);
        savedUser = userRepository.save(user);
    }

    // 도우미: 주어진 세션(번호표)을 들고 로그인 요청을 보낸다
    private ResultActions login(String username, String password, MockHttpSession session) throws Exception {
        String json = """
                {"username": "USERNAME", "password": "YOUR_PASSWORD"}
                """
                .replace("USERNAME", username)
                .replace("YOUR_PASSWORD", password);
        return mockMvc.perform(post("/api/auth/login").with(csrf())
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void login_success_returns200AndKeepsLogin() throws Exception {
        MockHttpSession session = new MockHttpSession();

        // 실행과 확인: 로그인하면 200이고 내 정보가 온다
        login("newuser1", "YOUR_TEST_PASSWORD", session)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("newuser1"))
                .andExpect(jsonPath("$.roles[0]").value("REQUESTER"))
                .andExpect(jsonPath("$.password").doesNotExist());

        // 확인: 같은 번호표로 잠긴 주소를 부르면 들어갈 수 있다
        mockMvc.perform(get("/api/requests/mine")
                        .session(session)
                        .header("X-Actor-Id", savedUser.getId()))
                .andExpect(status().isOk());
    }

    @Test
    void login_wrongPasswordAndUnknownUser_sameResponse() throws Exception {
        String wrongPasswordBody = login("newuser1", "YOUR_WRONG_PASSWORD", new MockHttpSession())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("LOGIN_FAILED"))
                .andReturn().getResponse().getContentAsString();

        String unknownUserBody = login("nobody", "YOUR_WRONG_PASSWORD", new MockHttpSession())
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        // 무엇이 틀렸는지 구분할 수 없어야 한다
        assertThat(unknownUserBody).isEqualTo(wrongPasswordBody);
    }

    @Test
    void login_success_changesSessionId() throws Exception {
        // 준비: 로그인 전에 이미 받은 번호표
        MockHttpSession session = new MockHttpSession();
        String idBeforeLogin = session.getId();

        login("newuser1", "YOUR_TEST_PASSWORD", session)
                .andExpect(status().isOk());

        // 확인: 로그인하면 번호가 바뀐다 (세션 고정 공격 방지)
        assertThat(session.getId()).isNotEqualTo(idBeforeLogin);
    }

    @Test
    void login_failed_passwordIsNotLogged(CapturedOutput output) throws Exception {
        login("newuser1", "YOUR_WRONG_PASSWORD", new MockHttpSession())
                .andExpect(status().isUnauthorized());

        assertThat(output).doesNotContain("YOUR_WRONG_PASSWORD");
    }

    @Test
    void me_afterLogin_returnsMyInfo() throws Exception {
        MockHttpSession session = new MockHttpSession();
        login("newuser1", "YOUR_TEST_PASSWORD", session)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId().intValue()))
                .andExpect(jsonPath("$.username").value("newuser1"))
                .andExpect(jsonPath("$.displayName").value("새사용자1"))
                .andExpect(jsonPath("$.roles[0]").value("REQUESTER"));
    }

    @Test
    void me_withoutLogin_isBlocked() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_afterLogin_sessionNoLongerWorks() throws Exception {
        // 준비: 로그인한 번호표
        MockHttpSession session = new MockHttpSession();
        login("newuser1", "YOUR_TEST_PASSWORD", session)
                .andExpect(status().isOk());

        // 실행과 확인: 로그아웃하면 서버의 보관함이 없어진다
        mockMvc.perform(post("/api/auth/logout").with(csrf()).session(session))
                .andExpect(status().isOk());
        assertThat(session.isInvalid()).isTrue();

        // 확인: 같은 번호표로 다시 부르면 막힌다
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_withoutLogin_returns401() throws Exception {
        mockMvc.perform(post("/api/auth/logout").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    // 도우미: 주어진 세션(번호표)으로 진짜 토큰을 받아 온다
    private String issueToken(MockHttpSession session) throws Exception {
        String body = mockMvc.perform(get("/api/auth/csrf").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    @Test
    void login_success_replacesCsrfToken() throws Exception {
        // 준비: 로그인하기 전에 받아 둔 토큰
        MockHttpSession session = new MockHttpSession();
        String issuedBeforeLogin = issueToken(session);

        login("newuser1", "YOUR_TEST_PASSWORD", session)
                .andExpect(status().isOk());

        // 확인: 로그인 전의 토큰은 더는 통하지 않는다
        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .header("X-CSRF-TOKEN", issuedBeforeLogin))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));

        // 확인: 로그인한 뒤 다시 받은 토큰은 통한다
        String issuedAfterLogin = issueToken(session);
        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .header("X-CSRF-TOKEN", issuedAfterLogin))
                .andExpect(status().isOk());
    }
}