package io.github.drugjangsu.sfas.expenditure;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ExpenditureRequestRepositoryTest {

    @Autowired
    ExpenditureRequestRepository requestRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    TestEntityManager em;

    // 예시: 저장하면 id가 생기고 상태는 DRAFT다
    @Test
    void save_assignsIdAndStartsAsDraft() {
        // 준비: 작성자를 먼저 저장한다
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");

        // 실행
        ExpenditureRequest saved = requestRepository.save(request);

        // 확인
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(RequestStatus.DRAFT);
    }

    // 직접 작성: 저장한 요청을 DB에서 다시 읽으면 값이 그대로다
    @Test
    void findById_returnsSavedRequest() {
        // 준비
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest saved = requestRepository.save(new ExpenditureRequest(
                requester, "출장 여비", ExpenditureCategory.TRAVEL, 300_000L, "지방 출장"));
        em.flush();
        em.clear();

        // 실행
        Optional<ExpenditureRequest> found = requestRepository.findById(saved.getId());

        // 확인
        assertThat(found).isPresent();
        ExpenditureRequest request = found.get();
        assertThat(request.getTitle()).isEqualTo("출장 여비");
        assertThat(request.getAmount()).isEqualTo(300_000L);
        assertThat(request.getCategory()).isEqualTo(ExpenditureCategory.TRAVEL);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.DRAFT);
        assertThat(request.getRequester().getId()).isEqualTo(requester.getId());
        assertThat(request.getSubmittedAt()).isNull();
        assertThat(request.getCreatedAt()).isNotNull();
        assertThat(request.getUpdatedAt()).isNotNull();
    }
    @Test
    void save_zeroAmount_fails() {
        // 준비: 작성자를 저장하고, 금액이 0인 요청을 만든다
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "금액 없는 요청", ExpenditureCategory.ETC, 0L, "CHECK 확인용");

        // 실행과 확인: 저장하면 DB가 거부해 예외가 나야 한다
        assertThatThrownBy(() -> requestRepository.saveAndFlush(request))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}