package io.github.drugjangsu.sfas.expenditure;

import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser
public class ExpenditureRequestControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ExpenditureRequestRepository requestRepository;

    @Test
    void create_returns201AndDraftOwnedByActor() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        String json = """
                {
                "title": "노트북 구매",
                "category": "GOODS",
                "amount": 1500000,
                "reason": "업무용 노트북 교체"
                }
                """;

        mockMvc.perform(post("/api/requests").with(csrf())
                        .header("X-Actor-Id", actor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.requesterId").value(actor.getId().intValue()))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.title").value("노트북 구매"))
                .andExpect(jsonPath("$.category").value("GOODS"))
                .andExpect(jsonPath("$.amount").value(1500000))
                .andExpect(jsonPath("$.reason").value("업무용 노트북 교체"));

        assertThat(requestRepository.count()).isEqualTo(1L);
    }

    @Test
    void create_ignoresStatusAndRequesterIdInBody() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        String json = """
                {
                "title": "노트북 구매",
                "category": "GOODS",
                "amount": 1500000,
                "reason": "업무용 노트북 교체",
                "status": "APPROVED",
                "requesterId": 999999
                }
                """;

        mockMvc.perform(post("/api/requests").with(csrf())
                        .header("X-Actor-Id", actor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.requesterId").value(actor.getId().intValue()));

    }

    @Test
    void update_notFound_returns404() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        mockMvc.perform(put("/api/requests/999999").with(csrf())
                        .header("X-Actor-Id", actor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "노트북 수리", "category": "SERVICE", "amount": 200000, "reason": "업무용 노트북 수리"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("REQUEST_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("요청을 찾을 수 없습니다"));
    }

    @Test
    void get_nonNumericId_returns400() throws Exception {
        // id 자리에 숫자가 아닌 글자 (가-8f)
        mockMvc.perform(get("/api/requests/abc")
                        .header("X-Actor-Id", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void delete_isNotSupported_returns405() throws Exception {
        // 삭제 API는 없다 (R10)
        mockMvc.perform(delete("/api/requests/1").with(csrf())
                        .header("X-Actor-Id", "1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    void get_withoutActorHeader_returns500WithoutDetails() throws Exception {
        // 헤더가 없다 (가-4). 예외의 문장이 응답에 나가면 안 된다
        mockMvc.perform(get("/api/requests/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("서버 오류가 발생했습니다"));
    }


    @Test
    void unknownPath_returns404() throws Exception {
        // 아예 없는 주소
        mockMvc.perform(get("/api/no-such-path")
                        .header("X-Actor-Id", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }


    @Test
    void get_returns200AndRequest() throws Exception {
        // 준비: 요청 하나를 DB에 넣는다
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest saved = requestRepository.save(new ExpenditureRequest(
                actor, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));

        // 실행과 확인
        mockMvc.perform(get("/api/requests/{id}", saved.getId())
                        .header("X-Actor-Id", actor.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId().intValue()))
                .andExpect(jsonPath("$.requesterId").value(actor.getId().intValue()))
                .andExpect(jsonPath("$.title").value("노트북 구매"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.decisions").isEmpty());
    }

    @Test
    void get_notFound_returns404() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        mockMvc.perform(get("/api/requests/999999")
                        .header("X-Actor-Id", actor.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("REQUEST_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("요청을 찾을 수 없습니다"));
    }

    @Test
    void listMine_returns200AndOnlyOwnRequestsNewestFirst() throws Exception {
        // 준비: 내가 두 건, 다른 사람이 한 건
        User me = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        User other = userRepository.save(
                new User("requester2", "not-a-real-hash", "요청자2"));
        requestRepository.save(new ExpenditureRequest(
                me, "첫 번째 요청", ExpenditureCategory.GOODS, 10_000L, "사유 1"));
        requestRepository.save(new ExpenditureRequest(
                me, "두 번째 요청", ExpenditureCategory.SERVICE, 20_000L, "사유 2"));
        requestRepository.save(new ExpenditureRequest(
                other, "다른 사람의 요청", ExpenditureCategory.ETC, 30_000L, "사유 3"));

        // 실행과 확인: 내 id로 목록을 부른다
        mockMvc.perform(get("/api/requests/mine")
                        .header("X-Actor-Id", me.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("두 번째 요청"))
                .andExpect(jsonPath("$[1].title").value("첫 번째 요청"));
    }

    @Test
    void update_returns200AndChangedContent() throws Exception {
        // 준비: 요청 하나를 DB에 넣는다
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest saved = requestRepository.save(new ExpenditureRequest(
                actor, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));
        String json = """
                {
                  "title": "노트북 수리",
                  "category": "SERVICE",
                  "amount": 200000,
                  "reason": "업무용 노트북 수리"
                }
                """;

        // 실행과 확인
        mockMvc.perform(put("/api/requests/{id}", saved.getId()).with(csrf())
                        .header("X-Actor-Id", actor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId().intValue()))
                .andExpect(jsonPath("$.title").value("노트북 수리"))
                .andExpect(jsonPath("$.category").value("SERVICE"))
                .andExpect(jsonPath("$.amount").value(200000))
                .andExpect(jsonPath("$.reason").value("업무용 노트북 수리"))
                .andExpect(jsonPath("$.requesterId").value(actor.getId().intValue()))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void update_ignoresStatusAndRequesterIdInBody() throws Exception {
        // 준비: 본문에 상태와 작성자를 몰래 넣는다
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest saved = requestRepository.save(new ExpenditureRequest(
                actor, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));
        String json = """
                {
                  "title": "노트북 수리",
                  "category": "SERVICE",
                  "amount": 200000,
                  "reason": "업무용 노트북 수리",
                  "status": "APPROVED",
                  "requesterId": 999999
                }
                """;

        // 실행과 확인: 넣은 값은 무시되고 상태와 작성자는 그대로다
        mockMvc.perform(put("/api/requests/{id}", saved.getId()).with(csrf())
                        .header("X-Actor-Id", actor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.requesterId").value(actor.getId().intValue()));
    }

    // 아래 테스트들이 함께 쓰는 도우미: actor의 이름으로 생성 요청을 보낸다
    private ResultActions postAs(User actor, String json) throws Exception {
        return mockMvc.perform(post("/api/requests").with(csrf())
                .header("X-Actor-Id", actor.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void create_amountZero_returns400() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        postAs(actor, """
                {"title": "노트북 구매", "category": "GOODS", "amount": 0, "reason": "업무용 노트북 교체"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void create_amountMissing_returns400() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        postAs(actor, """
                {"title": "노트북 구매", "category": "GOODS", "reason": "업무용 노트북 교체"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void create_blankTitle_returns400() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        postAs(actor, """
                {"title": "   ", "category": "GOODS", "amount": 1500000, "reason": "업무용 노트북 교체"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void create_amountOverMax_returns400() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        // 100억보다 1원 많다
        postAs(actor, """
                {"title": "노트북 구매", "category": "GOODS", "amount": 10000000001, "reason": "업무용 노트북 교체"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void create_amountAtMax_returns201() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        // 정확히 100억은 받아들인다
        postAs(actor, """
                {"title": "노트북 구매", "category": "GOODS", "amount": 10000000000, "reason": "업무용 노트북 교체"}
                """)
                .andExpect(status().isCreated());

        assertThat(requestRepository.count()).isEqualTo(1L);
    }

    @Test
    void update_amountZero_returns400AndKeepsContent() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest saved = requestRepository.save(new ExpenditureRequest(
                actor, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));

        mockMvc.perform(put("/api/requests/{id}", saved.getId()).with(csrf())
                        .header("X-Actor-Id", actor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "노트북 수리", "category": "SERVICE", "amount": 0, "reason": "업무용 노트북 수리"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        // 거절됐으므로 내용은 수정 전 그대로다
        assertThat(requestRepository.findById(saved.getId()).orElseThrow().getTitle())
                .isEqualTo("노트북 구매");
    }

    @Test
    void create_amountWithDecimal_returns400() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        // 원 아래 단위가 붙은 금액은 거절해야 한다 (가-7)
        postAs(actor, """
                {"title": "노트북 구매", "category": "GOODS", "amount": 1500000.9, "reason": "업무용 노트북 교체"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void create_brokenJson_returns400() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        // JSON이 중간에 끊겼다 (가-8d)
        postAs(actor, """
                {"title":
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void create_unknownCategory_returns400() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        // 집행 구분에 없는 값을 넣었다 (가-8a)
        postAs(actor, """
                {"title": "노트북 구매", "category": "FOO", "amount": 1500000, "reason": "업무용 노트북 교체"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void create_amountNegative_returns400() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        postAs(actor, """
                {"title": "노트북 구매", "category": "GOODS", "amount": -1, "reason": "업무용 노트북 교체"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void create_reasonMissing_returns400() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        // 사유 칸이 아예 없다
        postAs(actor, """
                {"title": "노트북 구매", "category": "GOODS", "amount": 1500000}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void create_amountAtMin_returns201() throws Exception {
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));

        // 정확히 1원은 받아들인다
        postAs(actor, """
                {"title": "노트북 구매", "category": "GOODS", "amount": 1, "reason": "업무용 노트북 교체"}
                """)
                .andExpect(status().isCreated());

        assertThat(requestRepository.count()).isEqualTo(1L);
    }

    @Test
    void submit_draft_returns200AndSubmitted() throws Exception {
        // 준비: DRAFT 요청 하나를 DB에 넣는다
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest saved = requestRepository.save(new ExpenditureRequest(
                actor, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));

        // 실행과 확인
        mockMvc.perform(post("/api/requests/{id}/submit", saved.getId()).with(csrf())
                        .header("X-Actor-Id", actor.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.submittedAt").isNotEmpty());
    }

    @Test
    void cancel_draft_returns200AndCanceled() throws Exception {
        // 준비: DRAFT 요청 하나를 DB에 넣는다
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest saved = requestRepository.save(new ExpenditureRequest(
                actor, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));

        // 실행과 확인
        mockMvc.perform(post("/api/requests/{id}/cancel", saved.getId()).with(csrf())
                        .header("X-Actor-Id", actor.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELED"))
                .andExpect(jsonPath("$.submittedAt").isEmpty());
    }

    @Test
    void submit_alreadySubmitted_returns409() throws Exception {
        // 준비: 이미 제출한 요청을 DB에 넣는다
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest request = new ExpenditureRequest(
                actor, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();
        ExpenditureRequest saved = requestRepository.save(request);

        // 실행과 확인
        mockMvc.perform(post("/api/requests/{id}/submit", saved.getId()).with(csrf())
                        .header("X-Actor-Id", actor.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"))
                .andExpect(jsonPath("$.message").value("현재 상태에서는 할 수 없는 작업입니다"));
    }

    @Test
    void update_approved_returns409AndKeepsAmount() throws Exception {
        // 준비: 승인까지 끝난 요청을 DB에 넣는다
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureRequest request = new ExpenditureRequest(
                actor, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();
        request.approve();
        ExpenditureRequest saved = requestRepository.save(request);

        // 실행과 확인: 금액을 바꾸려 하면 409다
        mockMvc.perform(put("/api/requests/{id}", saved.getId()).with(csrf())
                        .header("X-Actor-Id", actor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "노트북 구매", "category": "GOODS", "amount": 9000000, "reason": "업무용 노트북 교체"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));

        // 확인: 금액과 상태는 수정 전 그대로다
        assertThat(saved.getAmount()).isEqualTo(1_500_000L);
        assertThat(saved.getStatus()).isEqualTo(RequestStatus.APPROVED);
    }

    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"SUBMITTED", "APPROVED", "REJECTED", "CANCELED"})
    void update_notDraft_returns409AndKeepsRequest(RequestStatus status) throws Exception {
        // 준비: 목록에서 받은 상태의 요청을 DB에 넣는다
        ExpenditureRequest saved = savedRequestIn(status);

        // 실행과 확인: 수정하려 하면 409다
        mockMvc.perform(put("/api/requests/{id}", saved.getId()).with(csrf())
                        .header("X-Actor-Id", saved.getRequester().getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "모니터 구매", "category": "GOODS", "amount": 300000, "reason": "모니터 교체"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));

        // 확인: 금액과 상태는 그대로다
        assertThat(saved.getAmount()).isEqualTo(1_500_000L);
        assertThat(saved.getStatus()).isEqualTo(status);
    }

    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"SUBMITTED", "APPROVED", "REJECTED", "CANCELED"})
    void submit_notDraft_returns409AndKeepsStatus(RequestStatus status) throws Exception {
        ExpenditureRequest saved = savedRequestIn(status);

        mockMvc.perform(post("/api/requests/{id}/submit", saved.getId()).with(csrf())
                        .header("X-Actor-Id", saved.getRequester().getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));

        assertThat(saved.getStatus()).isEqualTo(status);
    }

    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"APPROVED", "REJECTED", "CANCELED"})
    void cancel_closed_returns409AndKeepsStatus(RequestStatus status) throws Exception {
        ExpenditureRequest saved = savedRequestIn(status);

        mockMvc.perform(post("/api/requests/{id}/cancel", saved.getId()).with(csrf())
                        .header("X-Actor-Id", saved.getRequester().getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));

        assertThat(saved.getStatus()).isEqualTo(status);
    }

    // 원하는 상태의 요청을 DB에 넣는다. 허용된 전이만 써서 그 상태까지 간다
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
