package com.rebootchan.service;

import com.rebootchan.config.AppProperties;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class HashingService {

    private final AppProperties appProperties;

    public HashingService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((appProperties.getIdentitySecret() + ":" + value).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }

    public String hmacShortId(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(appProperties.getIdentitySecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] bytes = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
            long firstLong = ByteBuffer.wrap(bytes, 0, Long.BYTES).getLong();
            byte[] compact = ByteBuffer.allocate(Long.BYTES).putLong(firstLong).array();
            return Base64.getUrlEncoder().withoutPadding().encodeToString(compact).substring(0, 8).toUpperCase();
        } catch (Exception e) {
            throw new IllegalStateException("Could not create anonymous id", e);
        }
    }
}
