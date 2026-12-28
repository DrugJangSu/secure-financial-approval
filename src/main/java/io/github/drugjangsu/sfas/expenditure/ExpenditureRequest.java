package io.github.drugjangsu.sfas.expenditure;

import io.github.drugjangsu.sfas.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "expenditure_requests")
public class ExpenditureRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false, updatable = false)
    private User requester;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, check = @CheckConstraint(constraint = "amount > 0"))
    private long amount;

    @Column(nullable = false, length = 1000)
    private String reason;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private ExpenditureCategory category;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private RequestStatus status;

    private LocalDateTime submittedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected ExpenditureRequest() {
    }

    public ExpenditureRequest(User requester, String title, ExpenditureCategory category,
                              long amount, String reason) {
        this.requester = requester;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.reason = reason;
        this.status = RequestStatus.DRAFT;
    }

    public void update(String title, ExpenditureCategory category, long amount, String reason) {
        if (this.status != RequestStatus.DRAFT) {
            throw new InvalidStateTransitionException(this.status, "수정");
        }
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.reason = reason;
    }

    public void submit() {
        if (this.status != RequestStatus.DRAFT) {
            throw new InvalidStateTransitionException(this.status, "제출");
        }
        this.status = RequestStatus.SUBMITTED;
        this.submittedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (this.status != RequestStatus.DRAFT && this.status != RequestStatus.SUBMITTED) {
            throw new InvalidStateTransitionException(this.status, "취소");
        }
        this.status = RequestStatus.CANCELED;
    }

    public void approve() {
        if (this.status != RequestStatus.SUBMITTED) {
            throw new InvalidStateTransitionException(this.status, "승인");
        }
        this.status = RequestStatus.APPROVED;
    }

    public void reject() {
        if (this.status != RequestStatus.SUBMITTED) {
            throw new InvalidStateTransitionException(this.status, "반려");
        }
        this.status = RequestStatus.REJECTED;
    }

    public Long getId() {
        return id;
    }

    public User getRequester() {
        return requester;
    }

    public String getTitle() {
        return title;
    }

    public long getAmount() {
        return amount;
    }

    public String getReason() {
        return reason;
    }

    public ExpenditureCategory getCategory() {
        return category;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
