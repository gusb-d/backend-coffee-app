package com.example.backend.repositories;

import com.example.backend.models.BrewMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BrewMethodRepository extends JpaRepository<BrewMethod, UUID>, JpaSpecificationExecutor<BrewMethod> {
}
