package com.example.backend.controllers;

import com.example.backend.dtos.BrewingEquipmentRequestDto;
import com.example.backend.dtos.BrewingEquipmentResponseDto;
import com.example.backend.dtos.PageResponseDto;
import com.example.backend.exceptions.ValidationException;
import com.example.backend.files.FileUpload;
import com.example.backend.mappers.BrewingEquipmentMapper;
import com.example.backend.models.BrewingEquipment;
import com.example.backend.models.EquipmentFileType;
import com.example.backend.models.EquipmentStatus;
import com.example.backend.models.FileDownload;
import com.example.backend.services.BrewingEquipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.EQUIPMENT)
@RequiredArgsConstructor
public class BrewingEquipmentController {

    private static final Set<String> SORTABLE_FIELDS =
            Set.of("name", "brand", "model", "price", "status", "createdAt", "updatedAt");

    private final BrewingEquipmentService brewingEquipmentService;
    private final BrewingEquipmentMapper brewingEquipmentMapper;

    /** GET /api/v1/equipment?status=IN_USE&search=hario&page=0&size=20&sort=name,asc */
    @GetMapping
    public ResponseEntity<PageResponseDto<BrewingEquipmentResponseDto>> findAll(
            @RequestParam(name = "status", required = false) EquipmentStatus status,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "sort", defaultValue = "name,asc") String sort) {
        var pageRequest = PageRequests.of(page, size, sort, SORTABLE_FIELDS);
        var result = brewingEquipmentService.findAll(status, search, pageRequest);
        return ResponseEntity.ok(PageResponseDto.from(result, brewingEquipmentMapper::toResponseDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BrewingEquipmentResponseDto> findById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(brewingEquipmentMapper.toResponseDto(brewingEquipmentService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<BrewingEquipmentResponseDto> create(@Valid @RequestBody BrewingEquipmentRequestDto request) {
        BrewingEquipment equipment = brewingEquipmentService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(equipment.getId())
                .toUri();
        return ResponseEntity.created(location).body(brewingEquipmentMapper.toResponseDto(equipment));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BrewingEquipmentResponseDto> update(
            @PathVariable("id") UUID id,
            @Valid @RequestBody BrewingEquipmentRequestDto request) {
        return ResponseEntity.ok(brewingEquipmentMapper.toResponseDto(brewingEquipmentService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        brewingEquipmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- Files: image | invoice | purchase-photo ----------

    @PutMapping(path = "/{id}/files/{fileType}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BrewingEquipmentResponseDto> uploadFile(
            @PathVariable("id") UUID id,
            @PathVariable("fileType") String fileType,
            @RequestPart("file") MultipartFile file) {
        BrewingEquipment equipment = brewingEquipmentService.uploadFile(id, toFileType(fileType), FileUpload.from(file));
        return ResponseEntity.ok(brewingEquipmentMapper.toResponseDto(equipment));
    }

    @GetMapping("/{id}/files/{fileType}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable("id") UUID id,
            @PathVariable("fileType") String fileType) {
        FileDownload download = brewingEquipmentService.downloadFile(id, toFileType(fileType));
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(download.metadata().getFileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.metadata().getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(download.resource());
    }

    @DeleteMapping("/{id}/files/{fileType}")
    public ResponseEntity<BrewingEquipmentResponseDto> deleteFile(
            @PathVariable("id") UUID id,
            @PathVariable("fileType") String fileType) {
        return ResponseEntity.ok(brewingEquipmentMapper.toResponseDto(brewingEquipmentService.deleteFile(id, toFileType(fileType))));
    }

    private static EquipmentFileType toFileType(String path) {
        return EquipmentFileType.fromPath(path)
                .orElseThrow(() -> new ValidationException("Validation failed",
                        Map.of("fileType", "Allowed values: image, invoice, purchase-photo")));
    }
}
