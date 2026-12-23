package io.github.drugjangsu.sfas.audit;


import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime occurredAt;

    @Column(updatable = false)
    private Long actorId;

    @Column(length = 30, updatable = false)
    private String actorUsername;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 40, updatable = false)
    private AuditAction action;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30, updatable = false)
    private AuditTargetType targetType;

    @Column(updatable = false)
    private Long targetId;

    @Column(length = 20, updatable = false)
    private String beforeStatus;

    @Column(length = 20, updatable = false)
    private String afterStatus;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10, updatable = false)
    private AuditResult result;

    @Column(length = 500, updatable = false)
    private String detail;

    protected AuditLog() {
    }

    public AuditLog(Long actorId, String actorUsername, AuditAction action,
                    AuditTargetType targetType, Long targetId,
                    String beforeStatus, String afterStatus,
                    AuditResult result, String detail) {
        this.actorId = actorId;
        this.actorUsername = actorUsername;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.beforeStatus = beforeStatus;
        this.afterStatus = afterStatus;
        this.result = result;
        this.detail = detail;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public Long getActorId() {
        return actorId;
    }

    public String getActorUsername() {
        return actorUsername;
    }

    public AuditResult getResult() {
        return result;
    }

    public AuditAction getAction() {
        return action;
    }

    public AuditTargetType getTargetType() {
        return targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public String getBeforeStatus() {
        return beforeStatus;
    }
    public String getAfterStatus() {
        return afterStatus;
    }

    public String getDetail() {
        return detail;
    }
}
