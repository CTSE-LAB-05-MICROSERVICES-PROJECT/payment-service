package com.example.payment_service.controllers;

import com.example.payment_service.models.Payment;
import com.example.payment_service.repositories.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentRepository paymentRepository;

    public PaymentController(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPaymentById(@PathVariable Long id) {
        return paymentRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Payment not found with id: " + id));
    }

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(@RequestBody Payment payment) {
        if (payment.getOrderId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("orderId is required");
        }
        if (payment.getMethod() == null || payment.getMethod().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("method is required");
        }
        if (payment.getAmount() <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("amount must be greater than 0");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentRepository.save(payment));
    }
}