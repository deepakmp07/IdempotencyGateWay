package org.example.idempotencyproject1.util;

import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.security.MessageDigest;
import java.util.Base64;

@Component
public class HashUtil {
    private final ObjectMapper mapper = new ObjectMapper();

    public HashUtil() {
    }

    public String hash(Object obj) {
        try {
            String json = this.mapper.writeValueAsString(obj);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(json.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
