package com.paymentflow.payment.kafka.service;

import com.paymentflow.payment.entity.PaymentCreatedEventEntity;
import com.paymentflow.payment.event.PaymentCreatedEvent;
import com.paymentflow.payment.repository.PaymentCreatedEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class PaymentCreatedEventConsumer {

    private final PaymentCreatedEventRepository paymentCreatedEventRepository;

    public PaymentCreatedEventConsumer(PaymentCreatedEventRepository paymentCreatedEventRepository) {
        this.paymentCreatedEventRepository = paymentCreatedEventRepository;
    }

    @KafkaListener(topics = "${paymentflow.kafka.topics.payment-created.name}", groupId = "payment-json-consumer-group")
    public void listen(PaymentCreatedEvent event) {
        System.out.println("Received message: " + event.toString());
        if(paymentCreatedEventRepository.findById(event.eventId()).isPresent()){
            System.out.println("Duplicate Message Received, Skipping:::::");
        }
        paymentCreatedEventRepository.save(convertEventToEntity(event));
    }

    private PaymentCreatedEventEntity convertEventToEntity(PaymentCreatedEvent event) {
        return new PaymentCreatedEventEntity(event.eventId(), event.eventType(), event.schemaVersion(), event.paymentId(), event.amount(), event.currency(), Instant.now());
    }
}
