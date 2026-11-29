package com.example.backend.models;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Brewing equipment owned (V60, AeroPress, Chemex...). */
@Entity
@Table(name = "brew_methods")
@Getter
@Setter
@NoArgsConstructor
public class BrewMethod {

    public static final String DEFAULT_CURRENCY = "MXN";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "brand", length = 100)
    private String brand;

    @Column(name = "model", length = 100)
    private String model;

    @Column(name = "price", precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = DEFAULT_CURRENCY;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private BrewMethodStatus status = BrewMethodStatus.IN_USE;

    @Column(name = "purchase_origin", length = 150)
    private String purchaseOrigin;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "key", column = @Column(name = "image_file_key")),
            @AttributeOverride(name = "contentType", column = @Column(name = "image_content_type")),
            @AttributeOverride(name = "fileName", column = @Column(name = "image_file_name")),
            @AttributeOverride(name = "sizeBytes", column = @Column(name = "image_size_bytes"))
    })
    private StoredFile image;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "key", column = @Column(name = "invoice_file_key")),
            @AttributeOverride(name = "contentType", column = @Column(name = "invoice_content_type")),
            @AttributeOverride(name = "fileName", column = @Column(name = "invoice_file_name")),
            @AttributeOverride(name = "sizeBytes", column = @Column(name = "invoice_size_bytes"))
    })
    private StoredFile invoice;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "key", column = @Column(name = "purchase_photo_file_key")),
            @AttributeOverride(name = "contentType", column = @Column(name = "purchase_photo_content_type")),
            @AttributeOverride(name = "fileName", column = @Column(name = "purchase_photo_file_name")),
            @AttributeOverride(name = "sizeBytes", column = @Column(name = "purchase_photo_size_bytes"))
    })
    private StoredFile purchasePhoto;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public StoredFile getFile(BrewMethodFileType fileType) {
        return switch (fileType) {
            case IMAGE -> image;
            case INVOICE -> invoice;
            case PURCHASE_PHOTO -> purchasePhoto;
        };
    }

    public void setFile(BrewMethodFileType fileType, StoredFile file) {
        switch (fileType) {
            case IMAGE -> image = file;
            case INVOICE -> invoice = file;
            case PURCHASE_PHOTO -> purchasePhoto = file;
        }
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
