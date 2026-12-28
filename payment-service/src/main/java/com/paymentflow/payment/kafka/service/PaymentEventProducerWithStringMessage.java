package com.paymentflow.payment.kafka.service;

import com.paymentflow.payment.config.kafka.KafkaTopicProperties;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Service
public class PaymentEventProducerWithStringMessage {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final KafkaTopicProperties kafkaTopicProperties;

    public PaymentEventProducerWithStringMessage(@Qualifier("kafkaTemplate") KafkaTemplate<String, String> kafkaTemplate, KafkaTopicProperties kafkaTopicProperties){
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaTopicProperties = kafkaTopicProperties;
    }

    public RecordMetadata publishMessage(String key, String message) {
        ProducerRecord<String, String> record = new ProducerRecord<>(kafkaTopicProperties.topics().paymentCreated().name(), key, message);
        CompletableFuture<SendResult<String, String>> future= kafkaTemplate.send(record);
        SendResult<String, String> result = null;
        try {
            result = future.get();
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Couldn't publish message to topic");
            throw new RuntimeException(e);
        }
        return result.getRecordMetadata();
    }
}
