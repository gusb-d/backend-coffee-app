package com.example.backend.models.catalogs;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

/** Universal brewing methods (V60, AeroPress, espresso...). */
@Getter
@Setter
@NoArgsConstructor
@Audited
@Entity
@Table(name = "brew_methods")
public class BrewMethod extends CatalogEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private BrewMethodCategory category;
}
