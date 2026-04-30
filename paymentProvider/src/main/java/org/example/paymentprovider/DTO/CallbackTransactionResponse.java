package org.example.paymentprovider.DTO;

public record CallbackTransactionResponse(
        Long id,
        Long amount,
        String status,
        String  jwt
        ) {
        public String getDate() {
                return  id + "|" + amount + "|" + status ;
        }
}
