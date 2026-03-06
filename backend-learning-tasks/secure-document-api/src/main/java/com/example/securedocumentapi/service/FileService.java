package com.example.securedocumentapi.service;

import com.example.securedocumentapi.exception.InvalidFileException;
import com.example.securedocumentapi.exception.ResourceNotFoundException;
import com.example.securedocumentapi.model.Document;
import com.example.securedocumentapi.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileService {

    private static final long MAX_SIZE_BYTES = 5 * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "png", "jpg");

    private final DocumentRepository documentRepository;
    private final Path uploadPath;

    public FileService(DocumentRepository documentRepository, @Value("${app.upload.dir}") String uploadDir) {
        this.documentRepository = documentRepository;
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadPath);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to create upload directory", ex);
        }
    }

    public Document upload(MultipartFile file, String title, String description, String uploadedBy) {
        validateFile(file);

        String extension = getExtension(file.getOriginalFilename());
        String storedFileName = UUID.randomUUID() + "." + extension;

        try {
            Path target = uploadPath.resolve(storedFileName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new InvalidFileException("Failed to store file");
        }

        Document document = new Document();
        document.setTitle((title == null || title.isBlank()) ? file.getOriginalFilename() : title);
        document.setDescription(description);
        document.setFileName(storedFileName);
        document.setFileType(file.getContentType());
        document.setFileSize(file.getSize());
        document.setUploadedBy(uploadedBy);

        return documentRepository.save(document);
    }

    public Document updateFile(Long id, MultipartFile file, String title, String description, String updatedBy) {
        Document document = getDocumentById(id);

        if (file != null && !file.isEmpty()) {
            validateFile(file);
            String extension = getExtension(file.getOriginalFilename());
            String storedFileName = UUID.randomUUID() + "." + extension;

            try {
                Path target = uploadPath.resolve(storedFileName);
                Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                throw new InvalidFileException("Failed to store file");
            }

            deletePhysicalFile(document.getFileName());
            document.setFileName(storedFileName);
            document.setFileType(file.getContentType());
            document.setFileSize(file.getSize());
        }

        if (title != null && !title.isBlank()) {
            document.setTitle(title);
        }

        if (description != null) {
            document.setDescription(description);
        }

        document.setUploadedBy(updatedBy);
        return documentRepository.save(document);
    }

    public Resource download(Long id) {
        Document document = getDocumentById(id);

        if (document.getFileName() == null || document.getFileName().isBlank()) {
            throw new ResourceNotFoundException("No file associated with document id: " + id);
        }

        Path filePath = uploadPath.resolve(document.getFileName()).normalize();
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                throw new ResourceNotFoundException("File not found for document id: " + id);
            }
            return resource;
        } catch (Exception ex) {
            throw new ResourceNotFoundException("File not found for document id: " + id);
        }
    }

    public Document getDocumentById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));
    }

    public void deleteFile(Long id) {
        Document document = getDocumentById(id);
        deletePhysicalFile(document.getFileName());
        documentRepository.delete(document);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File is required");
        }

        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidFileException("File size exceeds 5MB limit");
        }

        String fileName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String extension = getExtension(fileName);

        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new InvalidFileException("Invalid file type. Allowed types: pdf, png, jpg");
        }
    }

    private String getExtension(String fileName) {
        String clean = StringUtils.cleanPath(fileName == null ? "" : fileName);
        int idx = clean.lastIndexOf('.');
        if (idx == -1 || idx == clean.length() - 1) {
            return "";
        }
        return clean.substring(idx + 1);
    }

    private void deletePhysicalFile(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(uploadPath.resolve(fileName).normalize());
        } catch (IOException ignored) {
        }
    }
}
