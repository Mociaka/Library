package org.example.paymentprovider.conroller;

import org.example.paymentprovider.security.JwtSigner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment/security")
public class SecurityController {
    private final JwtSigner jwtSigner;
    @Autowired
    public SecurityController(JwtSigner jwtSigner) {
        this.jwtSigner = jwtSigner;
    }

    @GetMapping("/public-key")
    public ResponseEntity<String> getPublicKey() {
        return ResponseEntity.ok(jwtSigner.getPublicKey());
    }
}
