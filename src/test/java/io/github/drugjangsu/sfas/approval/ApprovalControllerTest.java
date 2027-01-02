package io.github.drugjangsu.sfas.approval;

import io.github.drugjangsu.sfas.expenditure.ExpenditureCategory;
import io.github.drugjangsu.sfas.expenditure.ExpenditureRequest;
import io.github.drugjangsu.sfas.expenditure.ExpenditureRequestRepository;
import io.github.drugjangsu.sfas.expenditure.RequestStatus;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser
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
        mockMvc.perform(post("/api/requests/{id}/approve", saved.getId()).with(csrf())
                        .header("X-Actor-Id", approver.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // 확인: 결재 대장에 한 줄이 남았다
        List<ApprovalDecision> decisions = decisionRepository.findAll();
        assertThat(decisions).hasSize(1);
        assertThat(decisions.get(0).getDecider().getId()).isEqualTo(approver.getId());
        assertThat(decisions.get(0).getDecision()).isEqualTo(DecisionResult.APPROVED);
    }

    @Test
    void reject_withReason_returns200AndSavesDecision() throws Exception {
        // 준비: 요청자가 제출까지 마친 요청, 그리고 승인자
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        User approver = userRepository.save(
                new User("approver1", "not-a-real-hash", "승인자1"));
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();
        ExpenditureRequest saved = requestRepository.save(request);

        // 실행과 확인: 승인자가 반려하면 상태가 바뀐다
        mockMvc.perform(post("/api/requests/{id}/reject", saved.getId()).with(csrf())
                        .header("X-Actor-Id", approver.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"comment": "견적서가 빠졌습니다"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));

        // 확인: 결재 대장에 한 줄이 남았다
        List<ApprovalDecision> decisions = decisionRepository.findAll();
        assertThat(decisions).hasSize(1);
        assertThat(decisions.get(0).getDecider().getId()).isEqualTo(approver.getId());
        assertThat(decisions.get(0).getDecision()).isEqualTo(DecisionResult.REJECTED);
        assertThat(decisions.get(0).getComment()).isEqualTo("견적서가 빠졌습니다");
    }

    @Test
    void reject_blankReason_returns400AndSavesNothing() throws Exception {
        // 준비: 요청자가 제출까지 마친 요청, 그리고 승인자
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        User approver = userRepository.save(
                new User("approver1", "not-a-real-hash", "승인자1"));
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();
        ExpenditureRequest saved = requestRepository.save(request);

        // 실행과 확인: 사유가 공백뿐이면 거절한다
        mockMvc.perform(post("/api/requests/{id}/reject", saved.getId()).with(csrf())
                        .header("X-Actor-Id", approver.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"comment": "   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        // 확인: 결재 대장은 비어 있고, 상태도 그대로다
        assertThat(decisionRepository.findAll()).isEmpty();
        assertThat(saved.getStatus()).isEqualTo(RequestStatus.SUBMITTED);
    }

    @Test
    void approve_withComment_returns200AndSavesComment() throws Exception {
        // 준비: 요청자가 제출까지 마친 요청, 그리고 승인자
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        User approver = userRepository.save(
                new User("approver1", "not-a-real-hash", "승인자1"));
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();
        ExpenditureRequest saved = requestRepository.save(request);

        // 실행과 확인: 의견을 적어 승인한다
        mockMvc.perform(post("/api/requests/{id}/approve", saved.getId()).with(csrf())
                        .header("X-Actor-Id", approver.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"comment": "예산 범위 안이라 승인합니다"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // 확인: 결재 대장에 의견이 남았다
        List<ApprovalDecision> decisions = decisionRepository.findAll();
        assertThat(decisions).hasSize(1);
        assertThat(decisions.get(0).getDecision()).isEqualTo(DecisionResult.APPROVED);
        assertThat(decisions.get(0).getComment()).isEqualTo("예산 범위 안이라 승인합니다");
    }

    @Test
    void reject_thenGet_showsDecisionToRequester() throws Exception {
        // 준비: 요청자가 제출까지 마친 요청, 그리고 승인자
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        User approver = userRepository.save(
                new User("approver1", "not-a-real-hash", "승인자1"));
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();
        ExpenditureRequest saved = requestRepository.save(request);

        // 준비: 승인자가 사유를 적어 반려한다
        mockMvc.perform(post("/api/requests/{id}/reject", saved.getId()).with(csrf())
                        .header("X-Actor-Id", approver.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"comment": "견적서가 빠졌습니다"}
                                """))
                .andExpect(status().isOk());

        // 실행과 확인: 요청자가 조회하면 누가 어떤 이유로 반려했는지 보인다
        mockMvc.perform(get("/api/requests/{id}", saved.getId())
                        .header("X-Actor-Id", requester.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.decisions.length()").value(1))
                .andExpect(jsonPath("$.decisions[0].decision").value("REJECTED"))
                .andExpect(jsonPath("$.decisions[0].deciderId").value(approver.getId().intValue()))
                .andExpect(jsonPath("$.decisions[0].comment").value("견적서가 빠졌습니다"));
    }


    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"DRAFT", "APPROVED", "REJECTED", "CANCELED"})
    void approve_notSubmitted_returns409AndSavesNothing(RequestStatus status) throws Exception {
        // 준비: 목록에서 받은 상태의 요청, 그리고 승인자
        ExpenditureRequest saved = savedRequestIn(status);
        User approver = userRepository.save(
                new User("approver1", "not-a-real-hash", "승인자1"));

        // 실행과 확인: 승인하려 하면 409다
        mockMvc.perform(post("/api/requests/{id}/approve", saved.getId()).with(csrf())
                        .header("X-Actor-Id", approver.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));

        // 확인: 결재 대장은 비어 있고, 상태도 그대로다
        assertThat(decisionRepository.findAll()).isEmpty();
        assertThat(saved.getStatus()).isEqualTo(status);
    }

    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"DRAFT", "APPROVED", "REJECTED", "CANCELED"})
    void reject_notSubmitted_returns409AndSavesNothing(RequestStatus status) throws Exception {
        // 준비: 목록에서 받은 상태의 요청, 그리고 승인자
        ExpenditureRequest saved = savedRequestIn(status);
        User approver = userRepository.save(
                new User("approver1", "not-a-real-hash", "승인자1"));

        // 실행과 확인: 사유를 적어 반려해도 409다
        mockMvc.perform(post("/api/requests/{id}/reject", saved.getId()).with(csrf())
                        .header("X-Actor-Id", approver.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"comment": "견적서가 빠졌습니다"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));

        // 확인: 결재 대장은 비어 있고, 상태도 그대로다
        assertThat(decisionRepository.findAll()).isEmpty();
        assertThat(saved.getStatus()).isEqualTo(status);
    }

    // 원하는 상태의 요청을 DB에 넣는다. 상태만 바꾸고 결재 대장에는 적지 않는다
    private ExpenditureRequest savedRequestIn(RequestStatus status) {
        User requester = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        switch (status) {
            case DRAFT -> {
            }
            case SUBMITTED -> request.submit();
            case CANCELED -> request.cancel();
            case APPROVED -> {
                request.submit();
                request.approve();
            }
            case REJECTED -> {
                request.submit();
                request.reject();
            }
        }
        return requestRepository.save(request);
    }

}