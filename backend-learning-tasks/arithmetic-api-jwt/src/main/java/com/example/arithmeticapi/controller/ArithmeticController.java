package com.example.arithmeticapi.controller;

import com.example.arithmeticapi.service.ArithmeticService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
public class ArithmeticController {

    private final ArithmeticService arithmeticService;

    public ArithmeticController(ArithmeticService arithmeticService) {
        this.arithmeticService = arithmeticService;
    }

    @GetMapping("/add")
    public BigDecimal add(@RequestParam BigDecimal a, @RequestParam BigDecimal b, Authentication authentication) {
        return arithmeticService.add(authentication.getName(), a, b);
    }

    @GetMapping("/subtract")
    public BigDecimal subtract(@RequestParam BigDecimal a, @RequestParam BigDecimal b, Authentication authentication) {
        return arithmeticService.subtract(authentication.getName(), a, b);
    }

    @GetMapping("/multiply")
    public BigDecimal multiply(@RequestParam BigDecimal a, @RequestParam BigDecimal b, Authentication authentication) {
        return arithmeticService.multiply(authentication.getName(), a, b);
    }

    @GetMapping("/divide")
    public BigDecimal divide(@RequestParam BigDecimal a, @RequestParam BigDecimal b, Authentication authentication) {
        return arithmeticService.divide(authentication.getName(), a, b);
    }

    @GetMapping("/history")
    public List<Map<String, Object>> history(Authentication authentication) {
        return arithmeticService.getHistory(authentication.getName());
    }
}
