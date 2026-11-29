package com.example.backend.services;

import com.example.backend.dtos.BrewingEquipmentRequestDto;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.exceptions.ValidationException;
import com.example.backend.files.FileTypeDetector;
import com.example.backend.files.FileUpload;
import com.example.backend.mappers.BrewingEquipmentMapper;
import com.example.backend.models.BrewingEquipment;
import com.example.backend.models.EquipmentFileType;
import com.example.backend.models.EquipmentStatus;
import com.example.backend.models.StoredFile;
import com.example.backend.repositories.BrewingEquipmentRepository;
import com.example.backend.security.CurrentUserProvider;
import com.example.backend.services.impl.BrewingEquipmentServiceImpl;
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
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BrewingEquipmentServiceImplTest {

    private static final byte[] PNG_BYTES = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x01};

    @Mock
    private BrewingEquipmentRepository brewingEquipmentRepository;

    @Mock
    private StorageService storageService;

    @Mock
    private CurrentUserProvider currentUserProvider;

    private final UUID userId = UUID.randomUUID();

    private BrewingEquipmentService brewingEquipmentService;
    private BrewingEquipment equipment;

    @BeforeEach
    void setUp() {
        brewingEquipmentService = new BrewingEquipmentServiceImpl(
                brewingEquipmentRepository, new BrewingEquipmentMapper(), storageService, currentUserProvider);
        equipment = new BrewingEquipment();
        equipment.setId(UUID.randomUUID());
        equipment.setName("V60");
        equipment.setUserId(userId);
        lenient().when(currentUserProvider.getUserId()).thenReturn(userId);
    }

    @Test
    void createShouldTrimFieldsAndDefaultCurrency() {
        when(brewingEquipmentRepository.save(any(BrewingEquipment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var request = new BrewingEquipmentRequestDto(
                "  AeroPress  ", "AeroPress", " ", new BigDecimal("899.00"), null, EquipmentStatus.IN_USE, "Amazon");

        BrewingEquipment created = brewingEquipmentService.create(request);

        assertThat(created.getName()).isEqualTo("AeroPress");
        assertThat(created.getModel()).isNull();
        assertThat(created.getCurrency()).isEqualTo("MXN");
        assertThat(created.getStatus()).isEqualTo(EquipmentStatus.IN_USE);
        assertThat(created.getUserId()).isEqualTo(userId);
    }

    @Test
    void findByIdShouldFailWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(brewingEquipmentRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> brewingEquipmentService.findById(id)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void uploadShouldStoreFileWithDetectedContentType() {
        when(brewingEquipmentRepository.findByIdAndUserId(equipment.getId(), userId)).thenReturn(Optional.of(equipment));

        brewingEquipmentService.uploadFile(equipment.getId(), EquipmentFileType.IMAGE, new FileUpload("my photo?.png", PNG_BYTES));

        StoredFile image = equipment.getImage();
        assertThat(image.getContentType()).isEqualTo(FileTypeDetector.IMAGE_PNG);
        assertThat(image.getFileName()).isEqualTo("my photo_.png");
        assertThat(image.getSizeBytes()).isEqualTo(PNG_BYTES.length);
        assertThat(image.getKey()).startsWith("equipment/" + equipment.getId() + "/image-").endsWith(".png");
        verify(storageService).store(eq(image.getKey()), eq(PNG_BYTES));
    }

    @Test
    void uploadShouldReplaceAndDeletePreviousFile() {
        equipment.setImage(new StoredFile("equipment/old.png", FileTypeDetector.IMAGE_PNG, "old.png", 10L));
        when(brewingEquipmentRepository.findByIdAndUserId(equipment.getId(), userId)).thenReturn(Optional.of(equipment));

        brewingEquipmentService.uploadFile(equipment.getId(), EquipmentFileType.IMAGE, new FileUpload("new.png", PNG_BYTES));

        verify(storageService).delete("equipment/old.png");
        assertThat(equipment.getImage().getKey()).isNotEqualTo("equipment/old.png");
    }

    @Test
    void uploadShouldRejectUnsupportedType() {
        when(brewingEquipmentRepository.findByIdAndUserId(equipment.getId(), userId)).thenReturn(Optional.of(equipment));
        byte[] pdf = "%PDF-1.7".getBytes(StandardCharsets.US_ASCII);

        // PDF is valid for invoices but not for images
        assertThatThrownBy(() -> brewingEquipmentService.uploadFile(
                equipment.getId(), EquipmentFileType.IMAGE, new FileUpload("doc.pdf", pdf)))
                .isInstanceOf(ValidationException.class);
        verify(storageService, never()).store(anyString(), any());
    }

    @Test
    void uploadShouldAcceptXmlInvoice() {
        when(brewingEquipmentRepository.findByIdAndUserId(equipment.getId(), userId)).thenReturn(Optional.of(equipment));
        byte[] xml = "<?xml version=\"1.0\"?><cfdi:Comprobante/>".getBytes(StandardCharsets.UTF_8);

        brewingEquipmentService.uploadFile(equipment.getId(), EquipmentFileType.INVOICE, new FileUpload("factura.xml", xml));

        assertThat(equipment.getInvoice().getContentType()).isEqualTo(FileTypeDetector.APPLICATION_XML);
        verify(storageService).store(startsWith("equipment/" + equipment.getId() + "/invoice-"), eq(xml));
    }

    @Test
    void deleteShouldRemoveEntityAndItsFiles() {
        equipment.setInvoice(new StoredFile("equipment/invoice.pdf", FileTypeDetector.APPLICATION_PDF, "f.pdf", 5L));
        when(brewingEquipmentRepository.findByIdAndUserId(equipment.getId(), userId)).thenReturn(Optional.of(equipment));

        brewingEquipmentService.delete(equipment.getId());

        verify(brewingEquipmentRepository).delete(equipment);
        verify(storageService).delete("equipment/invoice.pdf");
    }

    @Test
    void deleteFileShouldFailWhenThereIsNoFile() {
        when(brewingEquipmentRepository.findByIdAndUserId(equipment.getId(), userId)).thenReturn(Optional.of(equipment));

        assertThatThrownBy(() -> brewingEquipmentService.deleteFile(equipment.getId(), EquipmentFileType.PURCHASE_PHOTO))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
