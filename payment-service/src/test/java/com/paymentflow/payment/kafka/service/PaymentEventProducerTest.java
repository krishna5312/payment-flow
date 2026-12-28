package com.paymentflow.payment.kafka.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.KafkaException;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = "spring.kafka.admin.auto-create=false")
public class PaymentEventProducerTest {

    @Autowired
    PaymentEventProducerWithStringMessage paymentEventProducerWithStringMessage;

    @Test
    public void testPublishMessage() {
       var metadata = paymentEventProducerWithStringMessage.publishMessage("smoke-003", "paymentflow-smoke-test");
        System.out.printf("Topic: %s, partition: %d, offset: %d%n", metadata.topic(), metadata.partition(), metadata.offset());
    }

    @Disabled
    @Test
    public void testWhenKafkaIsNotAvailable(){
        assertThrows(KafkaException.class,
                () -> paymentEventProducerWithStringMessage.publishMessage("key","message"));
    }
}
