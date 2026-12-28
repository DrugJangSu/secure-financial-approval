package io.github.drugjangsu.sfas.expenditure;

import io.github.drugjangsu.sfas.user.User;
import org.junit.jupiter.api.Test;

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
}