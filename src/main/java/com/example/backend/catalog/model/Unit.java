package com.example.backend.catalog.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;

/** Mass and volume units. Values are always stored in g / ml; the factor converts to them. */
@Getter
@Setter
@NoArgsConstructor
@Audited
@Entity
@Table(name = "units")
public class Unit extends CatalogEntity {

    @Column(name = "symbol", nullable = false, length = 10)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit_type", nullable = false, length = 20)
    private UnitType unitType;

    /** How many base units (g or ml) one unit equals, e.g. 1 oz = 28.349523 g. */
    @Column(name = "factor_to_base", nullable = false, precision = 14, scale = 6)
    private BigDecimal factorToBase;
}
