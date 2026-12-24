package io.github.drugjangsu.sfas.user;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class SeedAccountLoaderTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    TestEntityManager em;

    @Test
    void load_createsFiveAccountWithRoles() {
        SeedAccountLoader loader = new SeedAccountLoader(userRepository);

        loader.load();
        em.flush();
        em.clear();

        assertThat(userRepository.count()).isEqualTo(5L);

        assertThat(userRepository.findByUsername("requester1").orElseThrow().getRoles()).containsExactly(Role.REQUESTER);
        assertThat(userRepository.findByUsername("approver1").orElseThrow().getRoles()).containsExactly(Role.APPROVER);
        assertThat(userRepository.findByUsername("dual1").orElseThrow().getRoles()).containsExactlyInAnyOrder(Role.REQUESTER, Role.APPROVER);
        assertThat(userRepository.findByUsername("auditor1").orElseThrow().getRoles()).containsExactly(Role.AUDITOR);
    }

    @Test
    void load_twice_keepsFiveAccounts() {
        SeedAccountLoader loader = new SeedAccountLoader(userRepository);

        loader.load();
        loader.load();
        em.flush();
        em.clear();

        assertThat(userRepository.count()).isEqualTo(5L);
    }
}
