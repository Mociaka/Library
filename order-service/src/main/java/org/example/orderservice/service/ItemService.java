package org.example.orderservice.service;

import org.example.orderservice.DTO.ItemDTO;
import org.example.orderservice.exception.DuplicateActiveOrderException;
import org.example.orderservice.exception.GlobalRuntimeException;
import org.example.orderservice.models.Item;
import org.example.orderservice.models.Order;
import org.example.orderservice.models.TransactionStatus;
import org.example.orderservice.repo.ItemRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ItemService {
    private final ItemRepo itemRepo;
    private final OrderService orderService;


    @Autowired
    public ItemService(ItemRepo itemRepo, OrderService orderService) {
        this.itemRepo = itemRepo;
        this.orderService = orderService;
    }

    public void save(List<Item> items) {
        try {
            itemRepo.saveAll(items);
        } catch (DataAccessException ex) {
            if (isDuplicateActiveOrder(ex)) {
                throw new DuplicateActiveOrderException(
                        "Active order for this book already exists"
                );
            }
            throw ex;
        }
    }

    public boolean isDuplicateActiveOrder(DataAccessException ex) {
        return ex.getMessage() != null &&
                ex.getMessage().contains("Duplicate active order");
    }

    @Transactional//
    public Order getOrderByItems(List<ItemDTO> items, UUID userId) {
        List<Long> ordersId = itemRepo.getOrderIdByItemId(items.stream().map(ItemDTO::id).toList());
        Order ordered = orderService.getOrdersById(ordersId).stream().filter(order -> order.getUserId().equals(userId)).toList().get(0);

        if (ordered != null  && ordered.getItems().size() == items.size()) {
            return ordered;
        }

        throw new GlobalRuntimeException("Order can't be created with mixed or missing items");
    }

    public boolean checkOnExistingItems(List<ItemDTO> items, UUID userId) {
        List<Long> ordersId = itemRepo.getOrderIdByItemId(items.stream().map(ItemDTO::id).toList());
        List<Order> ordersById = orderService.getOrdersById(ordersId);
        List<Order> orderList = ordersById.stream().filter(order -> order.getUserId().equals(userId)).toList();
        if (ordersId == null || ordersId.isEmpty()) {
            return false;
        } else return true;
    }

    public boolean check(UUID userId, UUID bookId) {
        List<Item> purchasedItems = itemRepo.findPurchasedItems(userId, bookId, TransactionStatus.SUCCESS);
        if (purchasedItems == null || purchasedItems.isEmpty()) {

            return true;
        }
        return false;
    }

    public void check(List<UUID> bookIds, UUID userId) {
        Set<UUID> set = new HashSet<>(bookIds);
        List<Order> userOrders = orderService.getOrdersByUserId(userId);

        for (Order order : userOrders) {

            List<Item> orderItems = order.getItems();
            if(orderItems.size() == bookIds.size()) {
                int i = 0;
                for (Item item : orderItems) {
                    if(set.contains(item.getBookId())){
                        i++;
                    }
                }
                if(i == orderItems.size()) {

                }
            }
        }
    }

    public List<Item> getPurchasedItems(List<UUID> bookIds, UUID userId) {
        return itemRepo.findPurchasedItems(bookIds, userId);
    }
}
