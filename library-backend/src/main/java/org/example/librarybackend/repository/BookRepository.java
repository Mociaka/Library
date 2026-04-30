package org.example.librarybackend.repository;

import org.example.librarybackend.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookRepository extends JpaRepository<Book, UUID> {
    @Query(value = """
        SELECT SUM(PRISE) FROM books 
        WHERE id IN :ids
        """, nativeQuery = true)
    Long getSumOfBooks(@Param("ids") List<UUID> ids);
    // (id, time, description, amount, balance, counter_name, comment, receipt_id)
    //        VALUES (:id, :time, :description, :amount, :balance, :counterName, :comment, :receiptId)
}
