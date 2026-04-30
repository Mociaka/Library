package org.example.paymentprovider.repo;

import org.example.paymentprovider.models.MonoStatement;
import org.example.paymentprovider.models.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepo extends JpaRepository<Transaction, String> {
    boolean existsByCommentTransactionId(String transactionId);

    List<Transaction> getTransactionsByCommentTransactionId(String commentTransactionId);

    Transaction getTransactionsById(Long id);
}
