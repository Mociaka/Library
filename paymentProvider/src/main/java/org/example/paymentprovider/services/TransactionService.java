package org.example.paymentprovider.services;

import org.example.paymentprovider.models.Transaction;
import org.example.paymentprovider.repo.TransactionRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;
@Service
public class TransactionService {
    private final TransactionRepo repository;

    @Autowired
    public TransactionService(TransactionRepo repository) {
        this.repository = repository;
    }

    public Transaction creat(Transaction transaction) {

        transaction.setCommentTransactionId(generateUniqueId());
        transaction.setTransactionStatus("in action");
        transaction.setAmount(transaction.getAmount() * 100); // бо в моно 100 це 1.00
        return repository.save(transaction);
    }

    public Transaction update(Transaction transaction) {
        return repository.save(transaction);
    }

    public Transaction getTransactionById(Long id) {
        return repository.getTransactionsById(id);
    }

    public Transaction getTransactionByCommentTransactionId(String commentTransactionId) {
        List<Transaction> transactionsByCommentTransactionId = repository.getTransactionsByCommentTransactionId(commentTransactionId);
        if (transactionsByCommentTransactionId.size() == 1) {
            return transactionsByCommentTransactionId.get(0);
        }
        throw new RuntimeException("Неможливе стан бд CommentTransactionId не єдине або не існує. перевірте бд");
    }

    public String generateUniqueId() {
        String id;
        do {
            id = "ti-" + (100000 + new Random().nextInt(900000));
        } while (repository.existsByCommentTransactionId(id));

        return id;
    }
}
