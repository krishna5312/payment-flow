package com.paymentflow.payment.controller;

import com.paymentflow.payment.data.CreatePaymentData;
import com.paymentflow.payment.dto.CreatePaymentDTO;
import com.paymentflow.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<CreatePaymentDTO> createPayment(@RequestBody @Valid CreatePaymentData createPaymentData,
                                                          @RequestHeader("Idempotency-Key") String key) {
        CreatePaymentDTO payment = paymentService.createPayment(createPaymentData, key);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreatePaymentDTO> getPaymentById(@PathVariable String id) {
        CreatePaymentDTO payment = paymentService.getPaymentById(id);
        return new ResponseEntity<>(payment, HttpStatus.OK);
    }
}
