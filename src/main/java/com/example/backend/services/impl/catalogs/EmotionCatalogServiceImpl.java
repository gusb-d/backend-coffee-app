package com.example.backend.services.impl.catalogs;

import com.example.backend.dtos.catalogs.EmotionRequestDto;
import com.example.backend.models.catalogs.Emotion;
import com.example.backend.repositories.catalogs.EmotionRepository;
import com.example.backend.services.catalogs.CatalogType;
import java.util.Locale;
import org.springframework.stereotype.Service;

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
