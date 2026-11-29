package com.example.backend.services;

import com.example.backend.dtos.BrewMethodRequestDto;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.exceptions.ValidationException;
import com.example.backend.files.FileTypeDetector;
import com.example.backend.files.FileUpload;
import com.example.backend.mappers.BrewMethodMapper;
import com.example.backend.models.BrewMethod;
import com.example.backend.models.BrewMethodFileType;
import com.example.backend.models.BrewMethodStatus;
import com.example.backend.models.StoredFile;
import com.example.backend.repositories.BrewMethodRepository;
import com.example.backend.services.impl.BrewMethodServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BrewMethodServiceImplTest {

    private static final byte[] PNG_BYTES = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x01};

    @Mock
    private BrewMethodRepository brewMethodRepository;

    @Mock
    private StorageService storageService;

    private BrewMethodService brewMethodService;
    private BrewMethod brewMethod;

    @BeforeEach
    void setUp() {
        brewMethodService = new BrewMethodServiceImpl(brewMethodRepository, new BrewMethodMapper(), storageService);
        brewMethod = new BrewMethod();
        brewMethod.setId(UUID.randomUUID());
        brewMethod.setName("V60");
    }

    @Test
    void createShouldTrimFieldsAndDefaultCurrency() {
        when(brewMethodRepository.save(any(BrewMethod.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var request = new BrewMethodRequestDto(
                "  AeroPress  ", "AeroPress", " ", new BigDecimal("899.00"), null, BrewMethodStatus.IN_USE, "Amazon");

        BrewMethod created = brewMethodService.create(request);

        assertThat(created.getName()).isEqualTo("AeroPress");
        assertThat(created.getModel()).isNull();
        assertThat(created.getCurrency()).isEqualTo("MXN");
        assertThat(created.getStatus()).isEqualTo(BrewMethodStatus.IN_USE);
    }

    @Test
    void findByIdShouldFailWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(brewMethodRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> brewMethodService.findById(id)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void uploadShouldStoreFileWithDetectedContentType() {
        when(brewMethodRepository.findById(brewMethod.getId())).thenReturn(Optional.of(brewMethod));

        brewMethodService.uploadFile(brewMethod.getId(), BrewMethodFileType.IMAGE, new FileUpload("my photo?.png", PNG_BYTES));

        StoredFile image = brewMethod.getImage();
        assertThat(image.getContentType()).isEqualTo(FileTypeDetector.IMAGE_PNG);
        assertThat(image.getFileName()).isEqualTo("my photo_.png");
        assertThat(image.getSizeBytes()).isEqualTo(PNG_BYTES.length);
        assertThat(image.getKey()).startsWith("brew-methods/" + brewMethod.getId() + "/image-").endsWith(".png");
        verify(storageService).store(eq(image.getKey()), eq(PNG_BYTES));
    }

    @Test
    void uploadShouldReplaceAndDeletePreviousFile() {
        brewMethod.setImage(new StoredFile("brew-methods/old.png", FileTypeDetector.IMAGE_PNG, "old.png", 10L));
        when(brewMethodRepository.findById(brewMethod.getId())).thenReturn(Optional.of(brewMethod));

        brewMethodService.uploadFile(brewMethod.getId(), BrewMethodFileType.IMAGE, new FileUpload("new.png", PNG_BYTES));

        verify(storageService).delete("brew-methods/old.png");
        assertThat(brewMethod.getImage().getKey()).isNotEqualTo("brew-methods/old.png");
    }

    @Test
    void uploadShouldRejectUnsupportedType() {
        when(brewMethodRepository.findById(brewMethod.getId())).thenReturn(Optional.of(brewMethod));
        byte[] pdf = "%PDF-1.7".getBytes(StandardCharsets.US_ASCII);

        // PDF is valid for invoices but not for images
        assertThatThrownBy(() -> brewMethodService.uploadFile(
                brewMethod.getId(), BrewMethodFileType.IMAGE, new FileUpload("doc.pdf", pdf)))
                .isInstanceOf(ValidationException.class);
        verify(storageService, never()).store(anyString(), any());
    }

    @Test
    void uploadShouldAcceptXmlInvoice() {
        when(brewMethodRepository.findById(brewMethod.getId())).thenReturn(Optional.of(brewMethod));
        byte[] xml = "<?xml version=\"1.0\"?><cfdi:Comprobante/>".getBytes(StandardCharsets.UTF_8);

        brewMethodService.uploadFile(brewMethod.getId(), BrewMethodFileType.INVOICE, new FileUpload("factura.xml", xml));

        assertThat(brewMethod.getInvoice().getContentType()).isEqualTo(FileTypeDetector.APPLICATION_XML);
        verify(storageService).store(startsWith("brew-methods/" + brewMethod.getId() + "/invoice-"), eq(xml));
    }

    @Test
    void deleteShouldRemoveEntityAndItsFiles() {
        brewMethod.setInvoice(new StoredFile("brew-methods/invoice.pdf", FileTypeDetector.APPLICATION_PDF, "f.pdf", 5L));
        when(brewMethodRepository.findById(brewMethod.getId())).thenReturn(Optional.of(brewMethod));

        brewMethodService.delete(brewMethod.getId());

        verify(brewMethodRepository).delete(brewMethod);
        verify(storageService).delete("brew-methods/invoice.pdf");
    }

    @Test
    void deleteFileShouldFailWhenThereIsNoFile() {
        when(brewMethodRepository.findById(brewMethod.getId())).thenReturn(Optional.of(brewMethod));

        assertThatThrownBy(() -> brewMethodService.deleteFile(brewMethod.getId(), BrewMethodFileType.PURCHASE_PHOTO))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
