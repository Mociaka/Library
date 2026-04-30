package org.example.orderservice.models;

import jakarta.persistence.*;
import org.example.orderservice.exception.GlobalRuntimeException;
import org.example.orderservice.service.OrderService;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private UUID userId;
    private Long amount;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<Item> items;
    private String status;



    public Order(Long amount, List<Item> items, String status, UUID userId) {
        this.amount = amount;
        this.items = items;
        this.status = status;
        this.userId = userId;
    }

    public Order() {
    }

    public Long getId() {
        return id;
    }
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public void markAsPending(OrderService orderService) {
        if (status.equals( TransactionStatus.CREATED)){
            status = TransactionStatus.PENDING;
            orderService.update(this);
        }
        if (status.equals( TransactionStatus.PENDING)){
            return;
        }
        throw new GlobalRuntimeException("Order " + id + " has been marked as " + status);
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", userId=" + userId +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                '}';
    }
}
