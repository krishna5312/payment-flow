package com.paymentflow.payment.config.kafka;

public record Topic(String name, int partitions, short replicas) {
}
