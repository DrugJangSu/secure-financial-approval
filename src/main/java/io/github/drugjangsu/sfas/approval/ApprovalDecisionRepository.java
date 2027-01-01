package io.github.drugjangsu.sfas.approval;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalDecisionRepository
        extends JpaRepository<ApprovalDecision, Long> {

    List<ApprovalDecision> findByRequestIdOrderByIdAsc(Long requestId);
}