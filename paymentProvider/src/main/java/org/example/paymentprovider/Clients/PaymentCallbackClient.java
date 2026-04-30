package org.example.paymentprovider.Clients;

import org.example.paymentprovider.DTO.CallbackTransactionResponse;
import org.example.paymentprovider.security.JwtSigner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaymentCallbackClient {

    private final RestClient restClient;

    public PaymentCallbackClient() {
        this.restClient = RestClient.builder().build();
    }

    public void callBackByURL(String url, CallbackTransactionResponse callbackTransactionResponse) {
        System.out.println(callbackTransactionResponse);
        restClient.post()
                .uri(url)
                .body(callbackTransactionResponse)
                .retrieve()
                .onStatus(
                        status -> status.isError(),
                        (request, response) -> {
                            String errorBody = new String(response.getBody().readAllBytes());
                            throw new RuntimeException(
                                    "Callback failed: " + response.getStatusCode() +
                                            " body=" + errorBody
                            );
                        }
                )
                .toBodilessEntity();
    }
}
