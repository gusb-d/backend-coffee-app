package com.example.backend.repositories.catalogs;

import com.example.backend.models.catalogs.Emotion;
import org.springframework.stereotype.Repository;

@Repository
public interface EmotionRepository extends CatalogRepository<Emotion> {
}
