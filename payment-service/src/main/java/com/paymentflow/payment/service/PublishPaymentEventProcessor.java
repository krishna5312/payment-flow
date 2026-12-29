package com.paymentflow.payment.service;

import com.paymentflow.payment.data.PaymentStatus;
import com.paymentflow.payment.data.PublishStatus;
import com.paymentflow.payment.entity.PaymentEntity;
import com.paymentflow.payment.entity.PublishPaymentEventEntity;
import com.paymentflow.payment.event.PaymentCreatedEvent;
import com.paymentflow.payment.kafka.service.PaymentCreatedEventProducer;
import com.paymentflow.payment.repository.PaymentRepository;
import com.paymentflow.payment.repository.PublishPaymentEventRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PublishPaymentEventProcessor {

    private final PublishPaymentEventRepository publishPaymentEventRepository;
    private final PaymentCreatedEventProducer paymentCreatedEventProducer;
    private final PaymentRepository paymentRepository;

    public PublishPaymentEventProcessor(PublishPaymentEventRepository publishPaymentEventRepository, PaymentCreatedEventProducer paymentCreatedEventProducer, PaymentRepository paymentRepository) {
        this.publishPaymentEventRepository = publishPaymentEventRepository;
        this.paymentCreatedEventProducer = paymentCreatedEventProducer;
        this.paymentRepository = paymentRepository;
    }

    @Scheduled(fixedDelay = 5000)
    public void processOutboxEvents() {
        List<PublishPaymentEventEntity> events = publishPaymentEventRepository.findAllByStatus(PublishStatus.PENDING);
        for (PublishPaymentEventEntity event : events) {
            paymentCreatedEventProducer.publishMessage(createMessageToPublish(event));
            event.setStatus(PublishStatus.PUBLISHED);
        }
        publishPaymentEventRepository.saveAllAndFlush(events);
    }

    private PaymentCreatedEvent createMessageToPublish(PublishPaymentEventEntity event) {
        Optional<PaymentEntity> payment =
                paymentRepository.findById(event.getPaymentUid());
        PaymentEntity paymentEntity = payment.get();
        return new PaymentCreatedEvent(event.getEventId(), getPaymentEventType(paymentEntity.getStatus().name()), event.getVersion(), event.getPaymentUid(), paymentEntity.getAmount(), paymentEntity.getCurrency());
    }

    private String getPaymentEventType(String status) {
        if (PaymentStatus.SUCCESS.equals(PaymentStatus.valueOf(status))) {
            return "PAYMENT_CREATED";
        } else if (PaymentStatus.ON_HOLD.equals(PaymentStatus.valueOf(status))) {
            return "PAYMENT_ON_HOLD";
        } else {
            return "PAYMENT_FAILED";
        }
    }

}
