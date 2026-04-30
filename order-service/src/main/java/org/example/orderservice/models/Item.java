package org.example.orderservice.models;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "items")
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private UUID bookId;

    private String name;
    private Long price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    public Item(String name, Long price, Order orderId) {
        this.name = name;
        this.price = price;
        order = orderId;
    }

    public Item(UUID bookId, String name, Long price) {
        this.bookId = bookId;
        this.name = name;
        this.price = price;
    }

    public Item() {
    }

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID id) {
        this.bookId = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getPrice() {
        return price;
    }

    public void setPrice(Long price) {
        this.price = price;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
