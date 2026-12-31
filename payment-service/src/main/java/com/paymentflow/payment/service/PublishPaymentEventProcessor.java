package com.paymentflow.payment.service;

import com.paymentflow.payment.data.PaymentStatus;
import com.paymentflow.payment.entity.PaymentEntity;
import com.paymentflow.payment.entity.PublishPaymentEventEntity;
import com.paymentflow.payment.event.PaymentCreatedEvent;
import com.paymentflow.payment.kafka.service.PaymentCreatedEventProducer;
import com.paymentflow.payment.repository.PaymentRepository;
import com.paymentflow.payment.repository.PublishPaymentEventRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.IntStream;

@Component
public class PublishPaymentEventProcessor {

    private final PublishPaymentEventRepository publishPaymentEventRepository;
    private final PaymentCreatedEventProducer paymentCreatedEventProducer;
    private final PaymentRepository paymentRepository;
    private final ExecutorService outboxExecutor;
    private final ExecutorService pollerPool = Executors.newFixedThreadPool(4);
    private final AtomicBoolean draining = new AtomicBoolean(false);

    public PublishPaymentEventProcessor(PublishPaymentEventRepository publishPaymentEventRepository, PaymentCreatedEventProducer paymentCreatedEventProducer, PaymentRepository paymentRepository, ExecutorService outboxExecutor) {
        this.publishPaymentEventRepository = publishPaymentEventRepository;
        this.paymentCreatedEventProducer = paymentCreatedEventProducer;
        this.paymentRepository = paymentRepository;
        this.outboxExecutor = outboxExecutor;
    }

    @Scheduled(fixedDelay = 200)
    public void triggerDrain() {
        // Prevent overlapping @Scheduled runs while pollers are actively draining
        if (!draining.compareAndSet(false, true)) {
            return;
        }

        List<CompletableFuture<Void>> pollers = IntStream.range(0, 4)
                .mapToObj(i -> CompletableFuture.runAsync(this::drainLoop, pollerPool))
                .toList();

        CompletableFuture.allOf(pollers.toArray(new CompletableFuture[0]))
                .whenComplete((res, ex) -> draining.set(false));
    }

    private void drainLoop() {
        while (true) {
            List<PublishPaymentEventEntity> events =
                    publishPaymentEventRepository.getPublishableMessagesInBatch(500);

            if (events.isEmpty()) {
                break;
            }

            List<UUID> sentIds = Collections.synchronizedList(new ArrayList<>(events.size()));

            List<CompletableFuture<Void>> futures = events.stream()
                    .map(event -> CompletableFuture.runAsync(() -> {
                        try {
                            paymentCreatedEventProducer.publishMessage(createMessageToPublish(event));
                            sentIds.add(event.getPaymentEventPublishUid());
                        } catch (Exception e) {
                            publishPaymentEventRepository.markForRetry(event.getPaymentEventPublishUid());
                        }
                    }, outboxExecutor))
                    .toList();

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            if (!sentIds.isEmpty()) {
                publishPaymentEventRepository.markAsPublished(sentIds);
            }
        }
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
