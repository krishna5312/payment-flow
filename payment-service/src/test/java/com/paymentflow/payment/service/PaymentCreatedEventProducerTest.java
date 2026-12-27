package com.paymentflow.payment.service;

import com.paymentflow.payment.event.PaymentCreatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@SpringBootTest
public class PaymentCreatedEventProducerTest {

    @Autowired
    private PaymentCreatedEventProducer paymentCreatedEventProducer;

    @Test
    void testSuccessfulMessage(){
        PaymentCreatedEvent event = new PaymentCreatedEvent(UUID.randomUUID(),"PaymentCreated", 1, UUID.randomUUID(), BigDecimal.valueOf(34.09),"GBP");
        var metadata = paymentCreatedEventProducer.publishMessage(event);
        System.out.printf("Topic: %s, partition: %d, offset: %d%n", metadata.topic(), metadata.partition(), metadata.offset());
    }

    @Test
    void testMessageWithSamePaymentIdGoesToSamePartition(){
        UUID paymentUid = UUID.randomUUID();
        PaymentCreatedEvent event = new PaymentCreatedEvent(UUID.randomUUID(),"PaymentCreated", 1, paymentUid, BigDecimal.valueOf(34.09),"GBP");
        var metadata = paymentCreatedEventProducer.publishMessage(event);
        System.out.printf("Topic: %s, partition: %d, offset: %d%n", metadata.topic(), metadata.partition(), metadata.offset());

        PaymentCreatedEvent event1 = new PaymentCreatedEvent(UUID.randomUUID(),"PaymentCreated", 1, paymentUid, BigDecimal.valueOf(34.09),"GBP");
        var recordMetadata = paymentCreatedEventProducer.publishMessage(event1);
        System.out.printf("Topic: %s, partition: %d, offset: %d%n", recordMetadata.topic(), recordMetadata.partition(), recordMetadata.offset());

        PaymentCreatedEvent event2 = new PaymentCreatedEvent(UUID.randomUUID(),"PaymentCreated", 1, paymentUid, BigDecimal.valueOf(34.09),"GBP");
        var metadata1 = paymentCreatedEventProducer.publishMessage(event2);
        System.out.printf("Topic: %s, partition: %d, offset: %d%n", metadata1.topic(), metadata1.partition(), metadata1.offset());

        PaymentCreatedEvent event3 = new PaymentCreatedEvent(UUID.randomUUID(),"PaymentCreated", 1, paymentUid, BigDecimal.valueOf(34.09),"GBP");
        var metadata2 = paymentCreatedEventProducer.publishMessage(event3);
        System.out.printf("Topic: %s, partition: %d, offset: %d%n", metadata2.topic(), metadata2.partition(), metadata2.offset());


    }
}
