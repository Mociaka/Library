package org.example.orderservice.security;

import jakarta.annotation.PostConstruct;
import org.example.orderservice.DTO.CallbackResponse;
import org.example.orderservice.client.PaymentClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;

@Component
public class CallbackJwtChecker {
    private final PaymentClient paymentClient;
    private PublicKey publicKey;
    @Autowired
    public CallbackJwtChecker(PaymentClient paymentClient) {
        this.paymentClient = paymentClient;
    }

    @PostConstruct
    public void init() {
        try {
            publicKey = loadPublicKey();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load keys", e);
        }
    }

    public boolean check(CallbackResponse callback) {
        String jwt = callback.getJwt();
        String[] jwtPart = jwt.split("\\.");

        String callbackData = callback.getData();
        if (callbackData == null || callbackData.isEmpty() || callbackData.equals(Arrays.toString(Base64.getDecoder().decode(jwtPart[0])))) {
            return false;
        }
        return verify(callbackData, jwtPart[1]);
    }

    public boolean verify(String data, String signatureBase64) {
        try {
            Signature verifier = Signature.getInstance("SHA256withRSA");
            verifier.initVerify(publicKey);
            verifier.update(data.getBytes(StandardCharsets.UTF_8));

            return verifier.verify(Base64.getDecoder().decode(signatureBase64));

        } catch (Exception e) {
            return false;
        }
    }

    private PublicKey loadPublicKey() throws Exception {
        String key = paymentClient.getPublicKey()
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(key);

        return KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(decoded));
    }
}
