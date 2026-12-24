package io.github.drugjangsu.sfas.audit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class AuditLogRepositoryTest {
    @Autowired
    AuditLogRepository auditLogRepository;

    @Autowired
    TestEntityManager em;

    @Test
    void save_thenFindById_returnsLog() {
        AuditLog saved = auditLogRepository.save(new AuditLog(
                1L, "approver1", AuditAction.REQUEST_APPROVED,
                AuditTargetType.EXPENDITURE_REQUEST, 7L,
                "SUBMITTED", "APPROVED", AuditResult.SUCCESS, null));
        em.flush();
        em.clear();

        Optional<AuditLog> found = auditLogRepository.findById(saved.getId());

        assertThat(found).isPresent();
        AuditLog log = found.get();
        assertThat(log.getActorId()).isEqualTo(1L);
        assertThat(log.getActorUsername()).isEqualTo("approver1");
        assertThat(log.getAction()).isEqualTo(AuditAction.REQUEST_APPROVED);
        assertThat(log.getTargetType()).isEqualTo(AuditTargetType.EXPENDITURE_REQUEST);
        assertThat(log.getTargetId()).isEqualTo(7L);
        assertThat(log.getBeforeStatus()).isEqualTo("SUBMITTED");
        assertThat(log.getAfterStatus()).isEqualTo("APPROVED");
        assertThat(log.getResult()).isEqualTo(AuditResult.SUCCESS);
        assertThat(log.getDetail()).isNull();
        assertThat(log.getOccurredAt()).isNotNull();

    }
}
