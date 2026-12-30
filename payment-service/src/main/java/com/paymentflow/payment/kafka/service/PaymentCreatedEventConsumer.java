package com.paymentflow.payment.kafka.service;

import com.paymentflow.payment.entity.PaymentCreatedEventEntity;
import com.paymentflow.payment.event.PaymentCreatedEvent;
import com.paymentflow.payment.repository.PaymentCreatedEventRepository;
import com.paymentflow.payment.service.PaymentCreatedEventBatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class PaymentCreatedEventConsumer {

    Logger log = LoggerFactory.getLogger(PaymentCreatedEventConsumer.class);

    private final PaymentCreatedEventRepository paymentCreatedEventRepository;
    private final PaymentCreatedEventBatchService paymentCreatedEventBatchService;

    public PaymentCreatedEventConsumer(PaymentCreatedEventRepository paymentCreatedEventRepository, PaymentCreatedEventBatchService paymentCreatedEventBatchService) {
        this.paymentCreatedEventRepository = paymentCreatedEventRepository;
        this.paymentCreatedEventBatchService = paymentCreatedEventBatchService;
    }

    @KafkaListener(
            topics = "${paymentflow.kafka.topics.payment-created.name}",
            groupId = "payment-json-consumer-group",
            concurrency = "3"
    )
    public void listenBatch(List<PaymentCreatedEvent> events) {
        if (events.isEmpty()) {
            return;
        }
        // Bulk insert all 250 events in a single JDBC batch / transaction
        List<PaymentCreatedEventEntity> entities = events.stream()
                .map(this::convertEventToEntity)
                .toList();

        paymentCreatedEventBatchService.saveBatchIgnoreDuplicates(entities);
    }

    private PaymentCreatedEventEntity convertEventToEntity(PaymentCreatedEvent event) {
        var entity = new PaymentCreatedEventEntity(event.eventType(), event.schemaVersion(), event.paymentId(), event.amount(), event.currency(), Instant.now());
        entity.setEventId(event.eventId());
        return entity;
    }
}
