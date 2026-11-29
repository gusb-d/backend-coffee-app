package com.example.backend.services.catalogs;

import com.example.backend.dtos.catalogs.EmotionRequestDto;
import com.example.backend.dtos.catalogs.GrindSizeRequestDto;
import com.example.backend.exceptions.ConflictException;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.exceptions.ValidationException;
import com.example.backend.models.catalogs.Emotion;
import com.example.backend.models.catalogs.EmotionValence;
import com.example.backend.models.catalogs.GrindSize;
import com.example.backend.repositories.catalogs.EmotionRepository;
import com.example.backend.repositories.catalogs.GrindSizeRepository;
import com.example.backend.services.impl.catalogs.EmotionCatalogServiceImpl;
import com.example.backend.services.impl.catalogs.GrindSizeCatalogServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private EmotionRepository emotionRepository;

    @Mock
    private GrindSizeRepository grindSizeRepository;

    private EmotionRequestDto emotionRequest(String code) {
        return new EmotionRequestDto(code, "  Feliz ", null, 10, null, "fel", "😊", "smile", "#f5b700",
                EmotionValence.POSITIVE);
    }

    @Test
    void createShouldNormalizeCodeAndFields() {
        var service = new EmotionCatalogServiceImpl(emotionRepository);
        when(emotionRepository.existsByCodeIgnoreCase("HAPPY")).thenReturn(false);
        when(emotionRepository.save(any(Emotion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Emotion emotion = service.create(emotionRequest(" happy "));

        assertThat(emotion.getCode()).isEqualTo("HAPPY");
        assertThat(emotion.getName()).isEqualTo("Feliz");
        assertThat(emotion.getAcronym()).isEqualTo("FEL");
        assertThat(emotion.getColorHex()).isEqualTo("#F5B700");
        assertThat(emotion.isActive()).isTrue();
    }

    @Test
    void createShouldRejectDuplicateCode() {
        var service = new EmotionCatalogServiceImpl(emotionRepository);
        when(emotionRepository.existsByCodeIgnoreCase("HAPPY")).thenReturn(true);

        assertThatThrownBy(() -> service.create(emotionRequest("happy"))).isInstanceOf(ConflictException.class);
        verify(emotionRepository, never()).save(any());
    }

    @Test
    void deactivateShouldKeepTheRow() {
        var service = new EmotionCatalogServiceImpl(emotionRepository);
        Emotion emotion = new Emotion();
        emotion.setId(1L);
        when(emotionRepository.findById(1L)).thenReturn(Optional.of(emotion));

        service.setActive(1L, false);

        assertThat(emotion.isActive()).isFalse();
        verify(emotionRepository, never()).delete(any());
    }

    @Test
    void findByIdShouldFailWhenMissing() {
        var service = new EmotionCatalogServiceImpl(emotionRepository);
        when(emotionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void grindSizeShouldRejectMaxMicronsBelowMin() {
        var service = new GrindSizeCatalogServiceImpl(grindSizeRepository);
        when(grindSizeRepository.existsByCodeIgnoreCase("MEDIUM")).thenReturn(false);
        var request = new GrindSizeRequestDto("MEDIUM", "Media", null, 40, true, "Arena", 900, 500);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(ValidationException.class);
        verify(grindSizeRepository, never()).save(any(GrindSize.class));
    }
}
