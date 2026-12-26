package io.github.drugjangsu.sfas.expenditure;

import java.util.List;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
public class ExpenditureRequestServiceTest {

    @Autowired
    ExpenditureRequestRepository requestRepository;

    @Autowired
    UserRepository userRepository;


    @Test
    void create_savesDraftOwnedByActor() {
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository);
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
                new ExpenditureRequestService(requestRepository, userRepository);
        ExpenditureCreateRequest body = new ExpenditureCreateRequest(
                "노트북 구매", ExpenditureCategory.GOODS, 1_500_500L, "업무용 노트북 교체");

        assertThatThrownBy(() -> service.create(999_999L, body)).isInstanceOf(IllegalArgumentException.class);

        assertThat(requestRepository.count()).isEqualTo(0L);
    }

    @Test
    void get_returnsRequest() {
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository);
        User actor = userRepository.save(
                new User("requester1", "not-a-real-hash", "요청자1"));
        ExpenditureResponse created = service.create(actor.getId(), new ExpenditureCreateRequest(
                "노트북 구매", ExpenditureCategory.GOODS, 1_500_000L, "업무용 노트북 교체"));

        ExpenditureResponse found = service.get(actor.getId(), created.id());

        assertThat(found.id()).isEqualTo(created.id());
        assertThat(found.requesterId()).isEqualTo(actor.getId());
        assertThat(found.title()).isEqualTo("노트북 구매");
        assertThat(found.status()).isEqualTo(RequestStatus.DRAFT);
    }

    @Test
    void get_unknown_fails() {
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository);

        assertThatThrownBy(() -> service.get(1L, 999_999L))
                .isInstanceOf(RequestNotFoundException.class);
    }

    @Test
    void listMine_returnsOnlyOwnRequestNewestFirst() {
        ExpenditureRequestService service =
                new ExpenditureRequestService(requestRepository, userRepository);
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
}
