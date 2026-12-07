package com.zenda.payment;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PaymentController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "service", "zenda-payment-service",
                "status", "UP"
        );
    }

    @GetMapping("/v1/students")
    public List<Map<String, Object>> getStudents() {
        return List.of(
                Map.of("id", 101, "name", "Rahul", "course", "Engineering"),
                Map.of("id", 102, "name", "Priya", "course", "Commerce"),
                Map.of("id", 103, "name", "Arjun", "course", "Science")
        );
    }

    @GetMapping("/v1/payments")
    public List<Map<String, Object>> getPayments() {
        return List.of(
                Map.of("paymentId", "PAY001", "studentId", 101,
                        "amount", 25000, "status", "SUCCESS"),
                Map.of("paymentId", "PAY002", "studentId", 102,
                        "amount", 18000, "status", "PENDING"),
                Map.of("paymentId", "PAY003", "studentId", 103,
                        "amount", 22000, "status", "SUCCESS")
        );
    }
}
