package org.example.orderservice.DTO;

import java.util.List;

public class OrderDTO {
    private Long id;
    private Long amount;
    private List<ItemDTO> items;
    private String status;

    public OrderDTO(String status,  Long amount, Long id) {
        this.status = status;
        this.amount = amount;
        this.id = id;
    }

    public OrderDTO() {
    }

    public Long getId() {
        return id;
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

    public List<ItemDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemDTO> items) {
        this.items = items;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
