package com.example.backend.models.catalogs;

import com.example.backend.models.audit.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

/**
 * Common fields of every catalog (default values shared by all users, managed by admins).
 * {@code code} is the stable English key used by clients; {@code name} is the display text.
 * Catalog rows are deactivated instead of deleted, so historical records keep their references.
 */
@Getter
@Setter
@Audited
@MappedSuperclass
public abstract class CatalogEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;
}
