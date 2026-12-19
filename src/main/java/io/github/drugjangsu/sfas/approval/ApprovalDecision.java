package io.github.drugjangsu.sfas.approval;

import io.github.drugjangsu.sfas.expenditure.ExpenditureRequest;
import io.github.drugjangsu.sfas.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "approval_decisions",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_approval_decisions_request_step",
                columnNames = {"request_id", "step"}))
public class ApprovalDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, updatable = false)
    private ExpenditureRequest request;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20, updatable = false)
    private ApprovalStep step;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "decider_id", nullable = false, updatable = false)
    private User decider;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20, updatable = false)
    private DecisionResult decision;

    @Column(length = 500, updatable = false)
    private String comment;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime decidedAt;

    protected ApprovalDecision() {
    }

    public ApprovalDecision(ExpenditureRequest request, ApprovalStep step, User decider,
                            DecisionResult decision, String comment) {
        this.request = request;
        this.step = step;
        this.decider = decider;
        this.decision = decision;
        this.comment = comment;
    }

    public Long getId() {
        return id;
    }

    public ExpenditureRequest getRequest() {
        return request;
    }

    public ApprovalStep getStep() {
        return step;
    }

    public User getDecider() {
        return decider;
    }

    public DecisionResult getDecision() {
        return decision;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }
}