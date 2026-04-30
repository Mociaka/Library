package org.example.paymentprovider.models;

public class TransactionStatus {

    public static final String SUCCESS = "Success";// гроші отримані

    public static final String CREATED = "Created";// створена, але ще не оплачена
    public static final String FAILED = "Failed";// щось пішло не так
    public static final String PENDING = "Pending";  // очікуємо оплату (виданий ti-XXX)
    public static final String CALLBACK_SENT = "CallbackSent";// callback успішно відправлений


//    EXPIRED         // час життя транзакції вийшов
}