package io.github.drugjangsu.sfas.expenditure;

import io.github.drugjangsu.sfas.user.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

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
}