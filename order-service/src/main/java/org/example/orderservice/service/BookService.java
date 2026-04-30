package org.example.orderservice.service;

import org.example.orderservice.DTO.ItemDTO;
import org.example.orderservice.client.BookClient;
import org.example.orderservice.models.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {
    private final BookClient bookClient;

    @Autowired
    public BookService(BookClient bookClient) {
        this.bookClient = bookClient;
    }

    public Long getAmount(List<ItemDTO> items) {
        return bookClient.getCorrectAmount(
                items.stream().map(ItemDTO::id).toList()
        );
    }
}
