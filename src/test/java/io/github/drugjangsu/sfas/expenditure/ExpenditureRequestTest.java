package io.github.drugjangsu.sfas.expenditure;

import io.github.drugjangsu.sfas.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExpenditureRequestTest {

    @Test
    void update_draft_changesContentAndStaysDraft() {
        // 준비: DRAFT 요청 하나 (DB 없이 new로 만든다)
        User requester = new User("requester1", "not-a-real-hash", "요청자1");
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");

        // 실행
        request.update("모니터 구매", ExpenditureCategory.GOODS, 300_000L, "모니터 교체");

        // 확인
        assertThat(request.getTitle()).isEqualTo("모니터 구매");
        assertThat(request.getAmount()).isEqualTo(300_000L);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.DRAFT);
    }

    @Test
    void submit_draft_becomesSubmittedAndRecordsSubmittedAt() {
        // 준비: DRAFT 요청 하나. 아직 제출한 적이 없다
        User requester = new User("requester1", "not-a-real-hash", "요청자1");
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        assertThat(request.getSubmittedAt()).isNull();

        // 실행
        request.submit();

        // 확인
        assertThat(request.getStatus()).isEqualTo(RequestStatus.SUBMITTED);
        assertThat(request.getSubmittedAt()).isNotNull();
    }

    @Test
    void update_submitted_throwsAndKeepsContent() {
        // 준비: 제출까지 마친 요청
        User requester = new User("requester1", "not-a-real-hash", "요청자1");
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();

        // 실행과 확인: 수정을 시키면 예외가 난다
        assertThatThrownBy(() ->
                request.update("모니터 구매", ExpenditureCategory.GOODS, 300_000L, "모니터 교체"))
                .isInstanceOf(InvalidStateTransitionException.class);

        // 확인: 내용과 상태는 수정 전 그대로다
        assertThat(request.getTitle()).isEqualTo("노트북 구매");
        assertThat(request.getAmount()).isEqualTo(1_500_000L);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.SUBMITTED);
    }

    @Test
    void cancel_draft_becomesCanceledAndSubmittedAtStaysEmpty() {
        // 준비: DRAFT 요청 하나. 제출한 적이 없다
        User requester = new User("requester1", "not-a-real-hash", "요청자1");
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");

        // 실행
        request.cancel();

        // 확인
        assertThat(request.getStatus()).isEqualTo(RequestStatus.CANCELED);
        assertThat(request.getSubmittedAt()).isNull();
    }

    @Test
    void cancel_submitted_becomesCanceledAndKeepsSubmittedAt() {
        // 준비: 제출까지 마친 요청
        User requester = new User("requester1", "not-a-real-hash", "요청자1");
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();

        // 실행
        request.cancel();

        // 확인
        assertThat(request.getStatus()).isEqualTo(RequestStatus.CANCELED);
        assertThat(request.getSubmittedAt()).isNotNull();
    }

    @Test
    void approve_submitted_becomesApproved() {
        // 준비: 제출까지 마친 요청
        User requester = new User("requester1", "not-a-real-hash", "요청자1");
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();

        // 실행
        request.approve();

        // 확인
        assertThat(request.getStatus()).isEqualTo(RequestStatus.APPROVED);
    }

    @Test
    void reject_submitted_becomesRejected() {
        // 준비: 제출까지 마친 요청
        User requester = new User("requester1", "not-a-real-hash", "요청자1");
        ExpenditureRequest request = new ExpenditureRequest(
                requester, "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");
        request.submit();

        // 실행
        request.reject();

        // 확인
        assertThat(request.getStatus()).isEqualTo(RequestStatus.REJECTED);
    }

    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"SUBMITTED", "APPROVED", "REJECTED", "CANCELED"})
    void update_notDraft_throwsAndKeepsStatus(RequestStatus status) {
        // 준비: 목록에서 받은 상태의 요청
        ExpenditureRequest request = requestIn(status);

        // 실행과 확인: 수정을 시키면 예외가 난다
        assertThatThrownBy(() ->
                request.update("모니터 구매", ExpenditureCategory.GOODS, 300_000L, "모니터 교체"))
                .isInstanceOf(InvalidStateTransitionException.class);

        // 확인: 상태는 그대로다
        assertThat(request.getStatus()).isEqualTo(status);
    }

    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"SUBMITTED", "APPROVED", "REJECTED", "CANCELED"})
    void submit_notDraft_throwsAndKeepsStatus(RequestStatus status) {
        ExpenditureRequest request = requestIn(status);

        assertThatThrownBy(() -> request.submit())
                .isInstanceOf(InvalidStateTransitionException.class);

        assertThat(request.getStatus()).isEqualTo(status);
    }

    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"APPROVED", "REJECTED", "CANCELED"})
    void cancel_closed_throwsAndKeepsStatus(RequestStatus status) {
        ExpenditureRequest request = requestIn(status);

        assertThatThrownBy(() -> request.cancel())
                .isInstanceOf(InvalidStateTransitionException.class);

        assertThat(request.getStatus()).isEqualTo(status);
    }

    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"DRAFT", "APPROVED", "REJECTED", "CANCELED"})
    void approve_notSubmitted_throwsAndKeepsStatus(RequestStatus status) {
        ExpenditureRequest request = requestIn(status);

        assertThatThrownBy(() -> request.approve())
                .isInstanceOf(InvalidStateTransitionException.class);

        assertThat(request.getStatus()).isEqualTo(status);
    }

    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"DRAFT", "APPROVED", "REJECTED", "CANCELED"})
    void reject_notSubmitted_throwsAndKeepsStatus(RequestStatus status) {
        ExpenditureRequest request = requestIn(status);

        assertThatThrownBy(() -> request.reject())
                .isInstanceOf(InvalidStateTransitionException.class);

        assertThat(request.getStatus()).isEqualTo(status);
    }

    // 원하는 상태의 요청을 만든다. 허용된 전이만 써서 그 상태까지 간다
    private ExpenditureRequest requestIn(RequestStatus status) {
        User requester = new User("requester1", "not-a-real-hash", "요청자1");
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
        return request;
    }
}