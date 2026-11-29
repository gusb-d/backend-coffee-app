package com.example.backend.repositories.catalogs;

import com.example.backend.models.catalogs.CatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;

/** Queries shared by every catalog repository. */
@NoRepositoryBean
public interface CatalogRepository<E extends CatalogEntity> extends JpaRepository<E, Long> {

    List<E> findAllByActiveTrueOrderBySortOrderAscNameAsc();

    List<E> findAllByOrderBySortOrderAscNameAsc();

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
}
