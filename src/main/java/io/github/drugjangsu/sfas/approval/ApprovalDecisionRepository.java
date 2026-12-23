package io.github.drugjangsu.sfas.approval;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalDecisionRepository
        extends JpaRepository<ApprovalDecision, Long> {
}