package com.example.backend.controllers;

import com.example.backend.dtos.BrewMethodRequestDto;
import com.example.backend.dtos.BrewMethodResponseDto;
import com.example.backend.dtos.PageResponseDto;
import com.example.backend.exceptions.ValidationException;
import com.example.backend.files.FileUpload;
import com.example.backend.mappers.BrewMethodMapper;
import com.example.backend.models.BrewMethod;
import com.example.backend.models.BrewMethodFileType;
import com.example.backend.models.BrewMethodStatus;
import com.example.backend.models.FileDownload;
import com.example.backend.services.BrewMethodService;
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
@RequestMapping(ApiPaths.BREW_METHODS)
@RequiredArgsConstructor
public class BrewMethodController {

    private static final Set<String> SORTABLE_FIELDS =
            Set.of("name", "brand", "model", "price", "status", "createdAt", "updatedAt");

    private final BrewMethodService brewMethodService;
    private final BrewMethodMapper brewMethodMapper;

    /** GET /api/v1/brew-methods?status=IN_USE&search=hario&page=0&size=20&sort=name,asc */
    @GetMapping
    public ResponseEntity<PageResponseDto<BrewMethodResponseDto>> findAll(
            @RequestParam(name = "status", required = false) BrewMethodStatus status,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "sort", defaultValue = "name,asc") String sort) {
        var pageRequest = PageRequests.of(page, size, sort, SORTABLE_FIELDS);
        var result = brewMethodService.findAll(status, search, pageRequest);
        return ResponseEntity.ok(PageResponseDto.from(result, brewMethodMapper::toResponseDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BrewMethodResponseDto> findById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(brewMethodMapper.toResponseDto(brewMethodService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<BrewMethodResponseDto> create(@Valid @RequestBody BrewMethodRequestDto request) {
        BrewMethod brewMethod = brewMethodService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(brewMethod.getId())
                .toUri();
        return ResponseEntity.created(location).body(brewMethodMapper.toResponseDto(brewMethod));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BrewMethodResponseDto> update(
            @PathVariable("id") UUID id,
            @Valid @RequestBody BrewMethodRequestDto request) {
        return ResponseEntity.ok(brewMethodMapper.toResponseDto(brewMethodService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        brewMethodService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- Files: image | invoice | purchase-photo ----------

    @PutMapping(path = "/{id}/files/{fileType}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BrewMethodResponseDto> uploadFile(
            @PathVariable("id") UUID id,
            @PathVariable("fileType") String fileType,
            @RequestPart("file") MultipartFile file) {
        BrewMethod brewMethod = brewMethodService.uploadFile(id, toFileType(fileType), FileUpload.from(file));
        return ResponseEntity.ok(brewMethodMapper.toResponseDto(brewMethod));
    }

    @GetMapping("/{id}/files/{fileType}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable("id") UUID id,
            @PathVariable("fileType") String fileType) {
        FileDownload download = brewMethodService.downloadFile(id, toFileType(fileType));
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
    public ResponseEntity<BrewMethodResponseDto> deleteFile(
            @PathVariable("id") UUID id,
            @PathVariable("fileType") String fileType) {
        return ResponseEntity.ok(brewMethodMapper.toResponseDto(brewMethodService.deleteFile(id, toFileType(fileType))));
    }

    private static BrewMethodFileType toFileType(String path) {
        return BrewMethodFileType.fromPath(path)
                .orElseThrow(() -> new ValidationException("Validation failed",
                        Map.of("fileType", "Allowed values: image, invoice, purchase-photo")));
    }
}
