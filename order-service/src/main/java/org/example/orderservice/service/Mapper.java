package org.example.orderservice.service;

import org.example.orderservice.DTO.ItemDTO;
import org.example.orderservice.DTO.OrderDTO;
import org.example.orderservice.models.Item;
import org.example.orderservice.models.Order;

import java.util.List;

public class Mapper {
    public static List<Item> dtoToItems(List<ItemDTO> dtos) {
        return dtos.stream().map(dto -> {
            return new Item(dto.id(), dto.name(), dto.price());
        }).toList();
    }

    public static OrderDTO OrderToOrderDTO(Order order) {
        return new OrderDTO(order.getStatus(), order.getAmount(), order.getId());
    }

    public static ItemDTO ItemToDTO(Item item) {
        return new ItemDTO(item.getBookId(), item.getName(), item.getPrice());
    }
}
