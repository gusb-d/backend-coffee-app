package com.example.backend.catalog.repository;

import com.example.backend.catalog.model.Emotion;
import org.springframework.stereotype.Repository;

@Repository
public interface EmotionRepository extends CatalogRepository<Emotion> {
}
