package com.paymentflow.payment.config.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.requests.OffsetCommitResponse;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@EnableConfigurationProperties(KafkaTopicProperties.class)
public class KafkaTopicConfig {

    @Bean
    public NewTopic paymentCreatedTopicKafkaTopicProperties(KafkaTopicProperties properties) {
        var topic = properties.topics().paymentCreated();

        return TopicBuilder.name(topic.name()).partitions(topic.partitions()).replicas(topic.replicas()).build();
    }
}
