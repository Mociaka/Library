package org.example.orderservice.repo;

import org.example.orderservice.models.Item;
import org.example.orderservice.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ItemRepo extends JpaRepository<Item, Long> {
    @Query(value = """
            SELECT order_id FROM items WHERE book_id in :itemsIds
            """, nativeQuery = true)
    List<Long> getOrderIdByItemId(@Param("itemsIds") List<UUID> itemsIds);

    @Query("""
            SELECT i
            FROM Item i
            JOIN i.order o
            WHERE i.bookId = :bookId
            AND o.userId = :userId
            AND o.status = :status
            """)
    List<Item> findPurchasedItems(UUID bookId, UUID userId, String status);

    @Query("""
            SELECT i
            FROM Item i
            JOIN i.order o
            WHERE i.bookId in :bookId
            AND o.userId = :userId
            """)
    List<Item> findPurchasedItems(List<UUID> bookId, UUID userId);
}
