package io.github.drugjangsu.sfas.auth;

import io.github.drugjangsu.sfas.user.Role;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class LoginUserServiceTest {

    @Autowired
    LoginUserService loginUserService;

    @Autowired
    UserRepository userRepository;

    @Test
    void load_existingUser_returnsIdAndAllRoles() {
        // 준비: 역할이 둘인 사용자
        User user = new User("dual1", "not-a-real-hash", "겸직자1");
        user.addRole(Role.REQUESTER);
        user.addRole(Role.APPROVER);
        User saved = userRepository.save(user);

        // 실행
        LoginUser found = (LoginUser) loginUserService.loadUserByUsername("dual1");

        // 확인: 번호와 해시가 같고, 역할 둘 다 ROLE_이 붙어 있다
        assertThat(found.getId()).isEqualTo(saved.getId());
        assertThat(found.getPassword()).isEqualTo("not-a-real-hash");
        assertThat(found.getAuthorities())
                .extracting("authority")
                .containsExactlyInAnyOrder("ROLE_REQUESTER", "ROLE_APPROVER");
    }

    @Test
    void load_unknownUser_throws() {
        assertThatThrownBy(() -> loginUserService.loadUserByUsername("nobody"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}