package com.paymentflow.payment.kafka.service;

import com.paymentflow.payment.config.kafka.KafkaTopicProperties;
import com.paymentflow.payment.event.PaymentCreatedEvent;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Service
public class PaymentCreatedEventProducer {

    private final KafkaTemplate<String, PaymentCreatedEvent> kafkaTemplate;
    private final KafkaTopicProperties kafkaTopicProperties;

    public PaymentCreatedEventProducer(@Qualifier("paymentEventKafkaTemplate") KafkaTemplate<String, PaymentCreatedEvent> kafkaTemplate, KafkaTopicProperties kafkaTopicProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaTopicProperties = kafkaTopicProperties;
    }

    public RecordMetadata publishMessage(PaymentCreatedEvent paymentCreatedEvent){
        ProducerRecord<String, PaymentCreatedEvent> producerRecord = new ProducerRecord<>(kafkaTopicProperties.topics().paymentCreated().name(), paymentCreatedEvent.paymentId().toString(), paymentCreatedEvent);
        CompletableFuture<SendResult<String, PaymentCreatedEvent>> future = kafkaTemplate.send(producerRecord);
        SendResult<String, PaymentCreatedEvent> result = null;
        try {
            result = future.get();
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Couldn't publish message to topic");
            throw new RuntimeException(e);
        }
        System.out.println("Producer Record" + result.getProducerRecord().value());
        return result.getRecordMetadata();
    }
}
