package com.example.backend.models.catalogs;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

/** Standard grind levels, from extra fine to extra coarse. Microns are approximate references. */
@Getter
@Setter
@NoArgsConstructor
@Audited
@Entity
@Table(name = "grind_sizes")
public class GrindSize extends CatalogEntity {

    @Column(name = "texture", length = 100)
    private String texture;

    @Column(name = "min_microns")
    private Integer minMicrons;

    @Column(name = "max_microns")
    private Integer maxMicrons;
}
