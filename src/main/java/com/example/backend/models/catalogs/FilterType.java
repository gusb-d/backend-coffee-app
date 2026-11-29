package com.example.backend.models.catalogs;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

/** Filter materials (paper, cloth, metal, none). */
@Getter
@Setter
@NoArgsConstructor
@Audited
@Entity
@Table(name = "filter_types")
public class FilterType extends CatalogEntity {
}
