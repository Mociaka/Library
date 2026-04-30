package org.example.paymentprovider.models;

import jakarta.persistence.*;

@Entity
@Table(name = "MonoStatement")
public class MonoStatement {
    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    private long time;
    private String description;
    private Long amount;
    private long balance;
    private String counterName;
    private String comment;

    public MonoStatement(String id, long time, String description, long amount, long balance, String counterName) {
        this.id = id;
        this.time = time;
        this.description = description;
        this.amount = amount;
        this.balance = balance;
        this.counterName = counterName;
    }

    public MonoStatement(String id, long time, String description, long amount, long balance, String counterName, String comment, String receiptId) {
        this.id = id;
        this.time = time;
        this.description = description;
        this.amount = amount;
        this.balance = balance;
        this.counterName = counterName;
        this.comment = comment;
        this.receiptId = receiptId;
    }

    public String getReceiptId() {
        return receiptId;
    }

    public void setReceiptId(String receiptId) {
        this.receiptId = receiptId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    private String receiptId;



    public MonoStatement() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public long getBalance() {
        return balance;
    }

    public void setBalance(long balance) {
        this.balance = balance;
    }

    public String getCounterName() {
        return counterName;
    }

    public void setCounterName(String counterName) {
        this.counterName = counterName;
    }
}
