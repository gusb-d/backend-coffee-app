package com.example.backend.models.catalogs;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

/** Milk and plant-based alternatives. No milk = no milk type selected. */
@Getter
@Setter
@NoArgsConstructor
@Audited
@Entity
@Table(name = "milk_types")
public class MilkType extends CatalogEntity {

    @Column(name = "is_plant_based", nullable = false)
    private boolean plantBased;
}
