package io.github.drugjangsu.sfas.expenditure;


import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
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

        mockMvc.perform(post("/api/requests")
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

        mockMvc.perform(post("/api/requests")
                .header("X-Actor-Id", actor.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.requesterId").value(actor.getId().intValue()));

    }
}
