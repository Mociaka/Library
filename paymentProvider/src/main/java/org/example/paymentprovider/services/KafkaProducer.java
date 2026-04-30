package org.example.paymentprovider.services;

import org.example.paymentprovider.DTO.CallbackTransactionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducer {
    @Value("${spring.kafka.topic}")
    private String topic;
    private final KafkaTemplate<String, CallbackTransactionResponse> kafkaTemplate;

    public KafkaProducer(KafkaTemplate<String, CallbackTransactionResponse> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(CallbackTransactionResponse callbackTransactionResponse) {
        kafkaTemplate.send(topic, callbackTransactionResponse);
    }
}