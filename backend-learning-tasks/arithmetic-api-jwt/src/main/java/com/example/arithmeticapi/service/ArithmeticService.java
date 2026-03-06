package com.example.arithmeticapi.service;

import com.example.arithmeticapi.exception.DivisionByZeroException;
import com.example.arithmeticapi.exception.RateLimitExceededException;
import com.example.arithmeticapi.model.OperationLog;
import com.example.arithmeticapi.repository.OperationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ArithmeticService {

    private static final int MAX_REQUESTS_PER_MINUTE = 10;
    private static final long WINDOW_SECONDS = 60L;

    private final OperationRepository operationRepository;
    private final Map<String, Deque<LocalDateTime>> userRequestWindow = new ConcurrentHashMap<>();

    public ArithmeticService(OperationRepository operationRepository) {
        this.operationRepository = operationRepository;
    }

    public BigDecimal add(String username, BigDecimal a, BigDecimal b) {
        checkRateLimit(username);
        BigDecimal result = a.add(b);
        saveOperation(username, "ADD", a, b, result);
        return result;
    }

    public BigDecimal subtract(String username, BigDecimal a, BigDecimal b) {
        checkRateLimit(username);
        BigDecimal result = a.subtract(b);
        saveOperation(username, "SUBTRACT", a, b, result);
        return result;
    }

    public BigDecimal multiply(String username, BigDecimal a, BigDecimal b) {
        checkRateLimit(username);
        BigDecimal result = a.multiply(b);
        saveOperation(username, "MULTIPLY", a, b, result);
        return result;
    }

    public BigDecimal divide(String username, BigDecimal a, BigDecimal b) {
        checkRateLimit(username);
        if (BigDecimal.ZERO.compareTo(b) == 0) {
            throw new DivisionByZeroException("Division by zero is not allowed.");
        }
        BigDecimal result = a.divide(b, 10, RoundingMode.HALF_UP).stripTrailingZeros();
        saveOperation(username, "DIVIDE", a, b, result);
        return result;
    }

    public List<Map<String, Object>> getHistory(String username) {
        List<OperationLog> logs = operationRepository.findByUsernameOrderByTimestampDesc(username);
        List<Map<String, Object>> response = new ArrayList<>();
        for (OperationLog log : logs) {
            response.add(Map.of(
                    "operation", log.getOperationType(),
                    "a", log.getNumber1(),
                    "b", log.getNumber2(),
                    "result", log.getResult()
            ));
        }
        return response;
    }

    private void saveOperation(String username, String operationType, BigDecimal a, BigDecimal b, BigDecimal result) {
        OperationLog log = new OperationLog(username, operationType, a, b, result, LocalDateTime.now());
        operationRepository.save(log);
    }

    private void checkRateLimit(String username) {
        LocalDateTime now = LocalDateTime.now();
        Deque<LocalDateTime> requests = userRequestWindow.computeIfAbsent(username, key -> new ArrayDeque<>());

        synchronized (requests) {
            while (!requests.isEmpty() && requests.peekFirst().isBefore(now.minusSeconds(WINDOW_SECONDS))) {
                requests.pollFirst();
            }

            if (requests.size() >= MAX_REQUESTS_PER_MINUTE) {
                throw new RateLimitExceededException("Rate limit exceeded. Try again later.");
            }

            requests.offerLast(now);
        }
    }
}
