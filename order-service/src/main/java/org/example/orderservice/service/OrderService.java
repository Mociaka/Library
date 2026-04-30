package org.example.orderservice.service;

import org.example.orderservice.models.Item;
import org.example.orderservice.models.Order;
import org.example.orderservice.repo.OrderRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderRepo orderRepo;

    @Autowired
    public OrderService(OrderRepo orderRepo) {
        this.orderRepo = orderRepo;
    }

    public Order createOder(Order order) {

        return orderRepo.save(order);

    }


    public Order getOrderById(Long id) {
        return orderRepo.getOrderById(id).orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public void update(Order order) {
        orderRepo.save(order);
    }

    @Transactional
    public List<Item> getItemsByUserId(UUID uuid) {
        return orderRepo.getOrdersByUserId(uuid).stream()
                .flatMap(order -> order.getItems().stream())
                .toList();
    }

    public List<Order> getOrdersById(List<Long> uuid) {
        return orderRepo.getOrdersById(uuid);
    }


    public List<Order> getOrdersByUserId(UUID userId) {
        return orderRepo.getOrdersByUserId(userId);
    }
}
