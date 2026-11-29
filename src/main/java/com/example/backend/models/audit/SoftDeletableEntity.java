package com.example.backend.models.audit;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Logical deletion for user data: rows are hidden instead of physically removed.
 * Entities add {@code @SQLRestriction("deleted_at IS NULL")} so deleted rows never appear in queries.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class SoftDeletableEntity extends AuditableEntity {

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "deleted_by")
    private UUID deletedBy;

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void markAsDeleted(UUID userId) {
        deletedAt = Instant.now();
        deletedBy = userId;
    }
}
