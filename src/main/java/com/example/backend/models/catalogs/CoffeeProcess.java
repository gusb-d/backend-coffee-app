package com.example.backend.models.catalogs;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

/** Post-harvest processing methods (washed, natural, honey...). */
@Getter
@Setter
@NoArgsConstructor
@Audited
@Entity
@Table(name = "coffee_processes")
public class CoffeeProcess extends CatalogEntity {
}
