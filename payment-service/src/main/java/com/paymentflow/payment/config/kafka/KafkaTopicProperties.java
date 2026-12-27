package payment.config.kafka;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "paymentflow.kafka")
public record KafkaTopicProperties(Topics topics) {
}
