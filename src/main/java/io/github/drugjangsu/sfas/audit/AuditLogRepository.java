package io.github.drugjangsu.sfas.audit;

import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface AuditLogRepository extends Repository<AuditLog, Long> {
    AuditLog save(AuditLog auditLog);

    Optional<AuditLog> findById(Long id);
}
