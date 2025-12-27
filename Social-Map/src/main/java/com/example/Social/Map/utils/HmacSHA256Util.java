package com.example.Social.Map.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Component
public class HmacSHA256Util {


    private  final String HMAC_SHA256 = "HmacSHA256";

    @Value("${app.hash.secret}")
    private String Key_hash;

    public  String hash(String input) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(Key_hash.getBytes(), HMAC_SHA256);
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(keySpec);

            byte[] bytes = mac.doFinal(input.getBytes());

            // Convert to hex string
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error while hashing", e);
        }
    }
}
