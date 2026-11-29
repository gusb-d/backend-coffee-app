package com.example.backend.catalog.controller.admin;

import com.example.backend.catalog.dto.CatalogRequest;
import com.example.backend.catalog.model.CatalogEntity;
import com.example.backend.catalog.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.function.Function;

/**
 * Admin CRUD shared by every catalog (only users with role ADMIN, see SecurityConfig).
 * DELETE deactivates instead of removing, so records that use the value keep working.
 */
public abstract class AbstractCatalogAdminController<E extends CatalogEntity, Q extends CatalogRequest, R> {

    private final CatalogService<E, Q> service;
    private final Function<E, R> toResponse;

    protected AbstractCatalogAdminController(CatalogService<E, Q> service, Function<E, R> toResponse) {
        this.service = service;
        this.toResponse = toResponse;
    }

    /** Every value, including inactive ones. */
    @GetMapping
    public ResponseEntity<List<R>> findAll() {
        return ResponseEntity.ok(service.findAll().stream().map(toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<R> findById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(toResponse.apply(service.findById(id)));
    }

    @PostMapping
    public ResponseEntity<R> create(@Valid @RequestBody Q request) {
        E entity = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(entity.getId())
                .toUri();
        return ResponseEntity.created(location).body(toResponse.apply(entity));
    }

    @PutMapping("/{id}")
    public ResponseEntity<R> update(@PathVariable("id") Long id, @Valid @RequestBody Q request) {
        return ResponseEntity.ok(toResponse.apply(service.update(id, request)));
    }

    /** Soft delete: the value disappears from the public catalog but stays in history. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable("id") Long id) {
        service.setActive(id, false);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<R> activate(@PathVariable("id") Long id) {
        return ResponseEntity.ok(toResponse.apply(service.setActive(id, true)));
    }
}
