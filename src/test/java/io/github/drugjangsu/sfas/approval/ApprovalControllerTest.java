package io.github.drugjangsu.sfas.approval;

import io.github.drugjangsu.sfas.expenditure.ExpenditureCategory;
import io.github.drugjangsu.sfas.expenditure.ExpenditureRequest;
import io.github.drugjangsu.sfas.expenditure.ExpenditureRequestRepository;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApprovalControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ExpenditureRequestRepository requestRepository;

    @Autowired
    ApprovalDecisionRepository decisionRepository;

    @Test
    void approve_submitted_returns200AndSavesDecision() throws Exception {
        // 준비: 요청자가 제출까지 마친 요청, 그리고 승인자
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        User approver = userRepository.save(
                new User("approver1", "not-a-real-hash", "승인자1"));
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();
        ExpenditureRequest saved = requestRepository.save(request);

        // 실행과 확인: 승인자가 승인하면 상태가 바뀐다
        mockMvc.perform(post("/api/requests/{id}/approve", saved.getId())
                        .header("X-Actor-Id", approver.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // 확인: 결재 대장에 한 줄이 남았다
        List<ApprovalDecision> decisions = decisionRepository.findAll();
        assertThat(decisions).hasSize(1);
        assertThat(decisions.get(0).getDecider().getId()).isEqualTo(approver.getId());
        assertThat(decisions.get(0).getDecision()).isEqualTo(DecisionResult.APPROVED);
    }
}