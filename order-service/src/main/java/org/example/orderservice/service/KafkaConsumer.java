package org.example.orderservice.service;

import org.example.orderservice.DTO.CallbackResponse;
import org.example.orderservice.models.Order;
import org.example.orderservice.models.TransactionStatus;
import org.example.orderservice.security.CallbackJwtChecker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumer {
    @Value("${spring.kafka.topic}")
    private String topic;
    private final CallbackJwtChecker callbackJwtChecker;
    private final OrderService orderService;

    @Autowired
    public KafkaConsumer(CallbackJwtChecker callbackJwtChecker, OrderService orderService) {
        this.callbackJwtChecker = callbackJwtChecker;
        this.orderService = orderService;
    }


    @KafkaListener(topics = "callbacks", groupId = "my-group")
    public void listen(CallbackResponse callback) {
        System.out.println("Received: " + callback.getData());

        Order order = orderService.getOrderById(callback.getId());
        System.out.println("Order: " + order);
        if (callbackJwtChecker.check(callback)) {
            System.out.println("JWT Check OK");
            if (callback.getAmount().equals(order.getAmount()) || callback.getAmount() >= order.getAmount()) {
                System.out.println("Sum is OK");
                order.setStatus(TransactionStatus.SUCCESS);
                orderService.update(order);
            }
        }else {
            order.setStatus(TransactionStatus.FAILED);
            orderService.update(order);
        }


    }
}