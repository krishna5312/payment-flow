package com.paymentflow.payment.config.kafka;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "paymentflow.kafka")
public record KafkaTopicProperties(Topics topics) {
}
