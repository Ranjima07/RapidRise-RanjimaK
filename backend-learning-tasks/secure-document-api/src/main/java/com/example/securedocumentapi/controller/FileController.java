package com.example.securedocumentapi.controller;

import com.example.securedocumentapi.model.Document;
import com.example.securedocumentapi.service.FileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.Map;

@RestController
@RequestMapping("/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Document> upload(@RequestPart("file") MultipartFile file,
                                           @RequestParam(required = false) String title,
                                           @RequestParam(required = false) String description,
                                           Authentication authentication) {
        String uploadedBy = authentication.getName();
        return ResponseEntity.ok(fileService.upload(file, title, description, uploadedBy));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> getFileMetadata(@PathVariable Long id, Authentication authentication) {
        Document document = fileService.getDocumentById(id);
        assertAuthorized(document, authentication);
        return ResponseEntity.ok(document);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Document> updateFile(@PathVariable Long id,
                                               @RequestPart(value = "file", required = false) MultipartFile file,
                                               @RequestParam(required = false) String title,
                                               @RequestParam(required = false) String description,
                                               Authentication authentication) {
        Document existing = fileService.getDocumentById(id);
        assertAuthorized(existing, authentication);
        return ResponseEntity.ok(fileService.updateFile(id, file, title, description, authentication.getName()));
    }

    @GetMapping("/{id}/link")
    public ResponseEntity<Map<String, String>> getDownloadLink(@PathVariable Long id,
                                                               Authentication authentication,
                                                               HttpServletRequest request) {
        Document document = fileService.getDocumentById(id);
        assertAuthorized(document, authentication);

        String link = ServletUriComponentsBuilder.fromRequestUri(request)
                .replacePath("/files/{id}/download")
                .buildAndExpand(id)
                .toUriString();
        return ResponseEntity.ok(Map.of("downloadUrl", link));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, Authentication authentication) {
        Document document = fileService.getDocumentById(id);
        assertAuthorized(document, authentication);
        Resource resource = fileService.download(id);

        String contentType = document.getFileType() != null ? document.getFileType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getFileName() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long id, Authentication authentication) {
        Document document = fileService.getDocumentById(id);
        assertAuthorized(document, authentication);
        fileService.deleteFile(id);
        return ResponseEntity.noContent().build();
    }

    private void assertAuthorized(Document document, Authentication authentication) {
        if (authentication == null) {
            throw new AccessDeniedException("Authentication is required");
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        boolean isOwner = authentication.getName().equalsIgnoreCase(document.getUploadedBy());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You are not authorized to access this file");
        }
    }
}
