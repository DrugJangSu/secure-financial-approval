package io.github.drugjangsu.sfas.user;

import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    TestEntityManager em;

    @Test
    void save_assignsId() {
        // 준비
        User user = new User("requester1", "not-a-real-hash", "요청자1");
        // 실행
        User saved = userRepository.save(user);
        // 확인
        assertThat(saved.getId()).isNotNull();
    }
    @Test
    void findByUsername_returnsUserWithRoles() {
        // 준비: 요청자 겸 승인자
        User user = new User("approver1", "not-a-real-hash", "승인자1");
        user.addRole(Role.REQUESTER);
        user.addRole(Role.APPROVER);
        userRepository.save(user);
        em.flush();   // 추가: 대기 중인 SQL을 지금 DB로 보낸다
        em.clear();   // 추가: 메모리 작업 공간을 비운다

        // 실행
        Optional<User> found = userRepository.findByUsername("approver1");

        // 확인
        assertThat(found).isPresent();
        assertThat(found.get().getRoles())
                .containsExactlyInAnyOrder(Role.REQUESTER, Role.APPROVER);
    }

    @Test
    void save_duplicateUsername_fails() {
        // 준비: 로그인 ID가 requester1인 사용자를 먼저 저장한다
        User first = new User("requester1", "not-a-real-hash", "요청자1");
        userRepository.saveAndFlush(first);

        // 실행과 확인: 같은 로그인 ID로 한 명 더 저장하면 예외가 나야 한다
        User second = new User("requester1", "not-a-real-hash", "다른 사람");
        assertThatThrownBy(() -> userRepository.saveAndFlush(second))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}