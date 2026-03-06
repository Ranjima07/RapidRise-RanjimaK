package com.example.securedocumentapi.repository;

import com.example.securedocumentapi.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {
}
