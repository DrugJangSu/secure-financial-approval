package io.github.drugjangsu.sfas.expenditure;

import java.util.List;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import io.github.drugjangsu.sfas.approval.ApprovalDecisionRepository;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
public class ExpenditureRequestServiceTest {

    @Autowired
    ExpenditureRequestRepository requestRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ApprovalDecisionRepository decisionRepository;

    @Autowired
    TestEntityManager em;

    @Test
    void create_savesDraftOwnedByActor() {
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository, decisionRepository);
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureCreateRequest body = new ExpenditureCreateRequest(
                "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체");

        ExpenditureResponse response = service.create(actor.getId(), body);

        assertThat(response.id()).isNotNull();
        assertThat(response.requesterId()).isEqualTo(actor.getId());
        assertThat(response.status()).isEqualTo(RequestStatus.DRAFT);
        assertThat(response.title()).isEqualTo("노트북 구매");
        assertThat(response.category()).isEqualTo(ExpenditureCategory.GOODS);
        assertThat(response.amount()).isEqualTo(1_500_000L);
        assertThat(response.reason()).isEqualTo("업무용 노트북 교체");

        assertThat(requestRepository.count()).isEqualTo(1L);
    }

    @Test
    void create_unknownActor_fails() {
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository, decisionRepository);
        ExpenditureCreateRequest body = new ExpenditureCreateRequest(
                "노트북 구매", ExpenditureCategory.GOODS, 1_500_500L, "업무용 노트북 교체");

        assertThatThrownBy(() -> service.create(999_999L, body)).isInstanceOf(IllegalArgumentException.class);

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void get_returnsRequest() {
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository, decisionRepository);
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureResponse created = service.create(actor.getId(), new ExpenditureCreateRequest(
                "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));

        ExpenditureDetailResponse found = service.get(actor.getId(), created.id());

        assertThat(found.id()).isEqualTo(created.id());
        assertThat(found.requesterId()).isEqualTo(actor.getId());
        assertThat(found.title()).isEqualTo("노트북 구매");
        assertThat(found.status()).isEqualTo(RequestStatus.DRAFT);
    }

    @Test
    void get_unknown_fails() {
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository, decisionRepository);

        assertThatThrownBy(() -> service.get(1L, 999_999L))
                .isInstanceOf(RequestNotFoundException.class);
    }

    @Test
    void listMine_returnsOnlyOwnRequestNewestFirst() {
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository, decisionRepository);
        User me = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        User other = userRepository.save(
                new User("requester2", "not-a-real-hash", "요청자2"));
        ExpenditureResponse first = service.create(me.getId(), new ExpenditureCreateRequest(
                "첫 번째 요청", ExpenditureCategory.GOODS, 10_000L, "사유 1"));
        ExpenditureResponse second = service.create(me.getId(), new ExpenditureCreateRequest(
                "두 번째 요청", ExpenditureCategory.GOODS, 20_000L, "사유 2"));
        service.create(other.getId(), new ExpenditureCreateRequest(
                "다른 사람의 요청", ExpenditureCategory.ETC, 30_000L, "사유 3"));

        List<ExpenditureResponse> mine = service.listMine(me.getId());

        assertThat(mine).hasSize(2);
        assertThat(mine.get(0).id()).isEqualTo(second.id());
        assertThat(mine.get(1).id()).isEqualTo(first.id());
        assertThat(mine).extracting(ExpenditureResponse::requesterId).containsOnly(me.getId());
    }

    @Test
    void update_changesContentAndKeepsOwnerAndStatus() {
        // 준비: 요청 하나를 만든다
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository, decisionRepository);
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureResponse created = service.create(actor.getId(), new ExpenditureCreateRequest(
                "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));

        // 실행: 네 칸을 모두 다른 값으로 수정한다
        service.update(actor.getId(), created.id(), new ExpenditureUpdateRequest(
                "노트북 수리", ExpenditureCategory.SERVICE, 200_000L, "업무용 노트북 수리"));
        em.clear();

        // 확인: DB에서 다시 읽는다
        ExpenditureDetailResponse found = service.get(actor.getId(), created.id());

        // 바뀌어야 하는 것
        assertThat(found.title()).isEqualTo("노트북 수리");
        assertThat(found.category()).isEqualTo(ExpenditureCategory.SERVICE);
        assertThat(found.amount()).isEqualTo(200_000L);
        assertThat(found.reason()).isEqualTo("업무용 노트북 수리");

        // 바뀌면 안 되는 것
        assertThat(found.requesterId()).isEqualTo(actor.getId());
        assertThat(found.status()).isEqualTo(RequestStatus.DRAFT);
    }

    @Test
    void update_unknownId_fails() {
        // 준비: 요청을 만들지 않는다
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository, decisionRepository);

        // 실행과 확인: 없는 요청 id(999999)를 수정하면 예외가 난다
        assertThatThrownBy(() -> service.update(1L, 999_999L, new ExpenditureUpdateRequest(
                "노트북 수리", ExpenditureCategory.SERVICE, 200_000L, "업무용 노트북 수리")))
                .isInstanceOf(RequestNotFoundException.class);
    }
}
