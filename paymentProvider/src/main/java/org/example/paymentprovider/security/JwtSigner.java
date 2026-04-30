package org.example.paymentprovider.security;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.*;
import java.util.Base64;

@Component
public class JwtSigner {

    private PrivateKey privateKey;
    private PublicKey publicKey;

    @PostConstruct
    public void init() {
        try {
            this.privateKey = loadPrivateKey("keys/private.pem");
            this.publicKey = loadPublicKey("keys/public.pem");
        } catch (Exception e) {
            throw new RuntimeException("Failed to load keys", e);
        }
    }

    // =========================
    // SIGN (payload.signature)
    // =========================
    public String sign(String data) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));

            String payload = Base64.getEncoder()
                    .encodeToString(data.getBytes(StandardCharsets.UTF_8));

            String sign = Base64.getEncoder()
                    .encodeToString(signature.sign());

            return payload + "." + sign;

        } catch (Exception e) {
            throw new RuntimeException("Signing failed", e);
        }
    }

    // =========================
    // VERIFY
    // =========================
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

    // =========================
    // PUBLIC KEY (для endpoint)
    // =========================
    public String getPublicKey() {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }

    // =========================
    // LOAD KEYS
    // =========================
    private PrivateKey loadPrivateKey(String path) throws Exception {
        String key = readKey(path)
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(key);

        return KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(decoded));
    }

    private PublicKey loadPublicKey(String path) throws Exception {
        String key = readKey(path)
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(key);

        return KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(decoded));
    }

    private String readKey(String path) throws Exception {
        try (InputStream is = new ClassPathResource(path).getInputStream()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}