package io.github.drugjangsu.sfas.approval;

import io.github.drugjangsu.sfas.expenditure.ExpenditureCategory;
import io.github.drugjangsu.sfas.expenditure.ExpenditureRequest;
import io.github.drugjangsu.sfas.expenditure.ExpenditureRequestRepository;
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
class ApprovalDecisionRepositoryTest {

    @Autowired
    ApprovalDecisionRepository decisionRepository;

    @Autowired
    ExpenditureRequestRepository requestRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    TestEntityManager em;

    @Test
    void save_thenFindById_returnsDecision() {
        // 준비: 작성자, 승인자, 요청을 먼저 저장한다
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        User approver = userRepository.save(
                new User("approver1", "not-a-real-hash", "승인자1"));
        ExpenditureRequest request = requestRepository.save(new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));

        // 준비: 승인 결정을 저장한다. 의견은 없다(null)
        ApprovalDecision saved = decisionRepository.save(new ApprovalDecision(
                request, ApprovalStep.APPROVAL, approver, DecisionResult.APPROVED, null));
        em.flush();
        em.clear();

        // 실행
        Optional<ApprovalDecision> found = decisionRepository.findById(saved.getId());

        // 확인
        assertThat(found).isPresent();
        ApprovalDecision decision = found.get();
        assertThat(decision.getRequest().getId()).isEqualTo(request.getId());
        assertThat(decision.getStep()).isEqualTo(ApprovalStep.APPROVAL);
        assertThat(decision.getDecider().getId()).isEqualTo(approver.getId());
        assertThat(decision.getDecision()).isEqualTo(DecisionResult.APPROVED);
        assertThat(decision.getComment()).isNull();
        assertThat(decision.getDecidedAt()).isNotNull();
    }

    @Test
    void save_sameRequestAndStepTwice_fails() {
        // 준비: 작성자, 승인자 두 명, 요청
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        User approver1 = userRepository.save(
                new User("approver1", "not-a-real-hash", "승인자1"));
        User approver2 = userRepository.save(
                new User("approver2", "not-a-real-hash", "승인자2"));
        ExpenditureRequest request = requestRepository.save(new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));

        // 준비: 첫 번째 결정(승인자1의 승인)을 저장한다
        decisionRepository.saveAndFlush(new ApprovalDecision(
                request, ApprovalStep.APPROVAL, approver1, DecisionResult.APPROVED, null));

        // 실행과 확인: 같은 요청, 같은 단계에 두 번째 결정(승인자2의 반려)을 저장하면 예외가 나야 한다
        ApprovalDecision second = new ApprovalDecision(
                request, ApprovalStep.APPROVAL, approver2, DecisionResult.REJECTED, "중복 확인용");
        assertThatThrownBy(() -> decisionRepository.saveAndFlush(second))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}