package com.example.backend.repositories;

import com.example.backend.models.BrewingEquipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BrewingEquipmentRepository extends JpaRepository<BrewingEquipment, UUID>, JpaSpecificationExecutor<BrewingEquipment> {

    /** Equipment of another user is reported as "not found", never as "forbidden". */
    Optional<BrewingEquipment> findByIdAndUserId(UUID id, UUID userId);
}
