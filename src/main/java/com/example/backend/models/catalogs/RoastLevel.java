package com.example.backend.models.catalogs;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

/** Roast levels (light to dark). */
@Getter
@Setter
@NoArgsConstructor
@Audited
@Entity
@Table(name = "roast_levels")
public class RoastLevel extends CatalogEntity {
}
