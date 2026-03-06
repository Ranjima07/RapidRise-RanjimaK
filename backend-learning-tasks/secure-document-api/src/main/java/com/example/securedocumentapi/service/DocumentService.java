package com.example.securedocumentapi.service;

import com.example.securedocumentapi.exception.ResourceNotFoundException;
import com.example.securedocumentapi.model.Document;
import com.example.securedocumentapi.model.DocumentRequest;
import com.example.securedocumentapi.repository.DocumentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public Document create(DocumentRequest request) {
        Document document = new Document();
        applyRequest(document, request);
        return documentRepository.save(document);
    }

    public Page<Document> getAll(int page, int size, String sortBy, String sortDir) {
        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return documentRepository.findAll(pageable);
    }

    public Document getById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));
    }

    public Document update(Long id, DocumentRequest request) {
        Document document = getById(id);
        applyRequest(document, request);
        return documentRepository.save(document);
    }

    public void delete(Long id) {
        Document document = getById(id);
        documentRepository.delete(document);
    }

    private void applyRequest(Document document, DocumentRequest request) {
        document.setTitle(request.getTitle());
        document.setDescription(request.getDescription());
        document.setFileName(request.getFileName());
        document.setFileType(request.getFileType());
        document.setFileSize(request.getFileSize());
        document.setUploadedBy(request.getUploadedBy());
    }
}
