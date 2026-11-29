package com.example.backend.catalog.service.impl;

import com.example.backend.catalog.dto.EmotionRequestDto;
import com.example.backend.catalog.model.CatalogType;
import com.example.backend.catalog.model.Emotion;
import com.example.backend.catalog.repository.EmotionRepository;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class EmotionCatalogServiceImpl extends AbstractCatalogService<Emotion, EmotionRequestDto> {

    public EmotionCatalogServiceImpl(EmotionRepository repository) {
        super(repository);
    }

    @Override
    public CatalogType getType() {
        return CatalogType.EMOTIONS;
    }

    @Override
    protected Emotion newEntity() {
        return new Emotion();
    }

    @Override
    protected void applySpecificFields(Emotion entity, EmotionRequestDto request) {
        entity.setAcronym(request.acronym().trim().toUpperCase(Locale.ROOT));
        entity.setEmoji(trimToNull(request.emoji()));
        entity.setIconKey(trimToNull(request.iconKey()));
        entity.setColorHex(request.colorHex() == null ? null : request.colorHex().toUpperCase(Locale.ROOT));
        entity.setValence(request.valence());
    }
}
