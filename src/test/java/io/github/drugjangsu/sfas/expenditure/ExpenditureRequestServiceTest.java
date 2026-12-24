package io.github.drugjangsu.sfas.expenditure;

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


}
