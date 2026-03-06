package com.example.arithmeticapi.repository;

import com.example.arithmeticapi.model.OperationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperationRepository extends JpaRepository<OperationLog, Long> {

    List<OperationLog> findByUsernameOrderByTimestampDesc(String username);
}
