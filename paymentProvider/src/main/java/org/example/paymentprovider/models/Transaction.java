package org.example.paymentprovider.models;

import jakarta.persistence.*;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String commentTransactionId;
    @Column(unique = true, nullable = false)
    private Long id;
    private Long amount;
    private String transactionStatus;
    private String callbackUrl;
    private String returnUrl;

    public Transaction(String commentTransactionId, Long id, Long amount, String transactionStatus, String callbackUrl, String returnUrl) {
        this.commentTransactionId = commentTransactionId;
        this.id = id;
        this.amount = amount;
        this.transactionStatus = transactionStatus;
        this.callbackUrl = callbackUrl;
        this.returnUrl = returnUrl;
    }

    public Transaction() {
    }

    public String getCommentTransactionId() {
        return commentTransactionId;
    }

    public void setCommentTransactionId(String commentTransactionId) {
        this.commentTransactionId = commentTransactionId;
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

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }
}
