package org.example.paymentprovider.repo;


import org.example.paymentprovider.models.MonoStatement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface MonoStatementRepo extends JpaRepository<MonoStatement, String> {

    @Modifying(clearAutomatically = true)   // обов’язково для native insert
    @Transactional                          // можна тут або на сервісі
    @Query(value = """
        INSERT INTO mono_statement
        (id, time, description, amount, balance, counter_name, comment, receipt_id)
        VALUES (:id, :time, :description, :amount, :balance, :counterName, :comment, :receiptId)
        """, nativeQuery = true)
    void create(
            @Param("id") String id,
            @Param("time") long time,
            @Param("description") String description,
            @Param("amount") long amount,
            @Param("balance") long balance,
            @Param("counterName") String counterName,
            @Param("comment") String comment,
            @Param("receiptId") String receiptId
    );

    List<MonoStatement> getByComment(String comment);
}
