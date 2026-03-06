package com.example.arithmeticapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "operation_log")
public class OperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(name = "operation_type", nullable = false)
    private String operationType;

    @Column(name = "number1", nullable = false, precision = 19, scale = 4)
    private BigDecimal number1;

    @Column(name = "number2", nullable = false, precision = 19, scale = 4)
    private BigDecimal number2;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal result;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public OperationLog() {
    }

    public OperationLog(String username, String operationType, BigDecimal number1, BigDecimal number2, BigDecimal result, LocalDateTime timestamp) {
        this.username = username;
        this.operationType = operationType;
        this.number1 = number1;
        this.number2 = number2;
        this.result = result;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public BigDecimal getNumber1() {
        return number1;
    }

    public void setNumber1(BigDecimal number1) {
        this.number1 = number1;
    }

    public BigDecimal getNumber2() {
        return number2;
    }

    public void setNumber2(BigDecimal number2) {
        this.number2 = number2;
    }

    public BigDecimal getResult() {
        return result;
    }

    public void setResult(BigDecimal result) {
        this.result = result;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
