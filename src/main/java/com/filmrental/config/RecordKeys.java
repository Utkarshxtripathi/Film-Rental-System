package com.filmrental.config;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Stable, URL-safe record references that keep Sakila primary keys out of responses. */
@Component
public class RecordKeys {
    public enum Kind {
        FILM(1), ACTOR(2), CUSTOMER(3), STORE(4);

        private final int code;
        Kind(int code) { this.code = code; }
    }

    private final SecretKeySpec key;

    public RecordKeys(@Value("${FILM_RENTAL_RECORD_KEY_SECRET:}") String configuredKey) {
        byte[] bytes = new byte[32];
        if (configuredKey.isBlank()) {
            new SecureRandom().nextBytes(bytes);
        } else {
            bytes = Base64.getDecoder().decode(configuredKey);
            if (bytes.length != 32) throw new IllegalArgumentException("Record key secret must encode 32 bytes.");
        }
        this.key = new SecretKeySpec(bytes, "AES");
    }

    public String encode(Kind kind, int id) {
        byte[] record = ByteBuffer.allocate(16).putInt(kind.code).putInt(id).array();
        try {
            return Base64.getUrlEncoder().withoutPadding().encodeToString(transform(Cipher.ENCRYPT_MODE, record));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Could not create a record link.", ex);
        }
    }

    public int decode(Kind kind, String reference) {
        if (reference != null && reference.length() == 32) {
            try {
                ByteBuffer record = ByteBuffer.wrap(transform(Cipher.DECRYPT_MODE, Base64.getUrlDecoder().decode(reference)));
                int code = record.getInt();
                int id = record.getInt();
                if (code == kind.code && id > 0 && record.getLong() == 0) return id;
            } catch (GeneralSecurityException | IllegalArgumentException ignored) {
                // An invalid reference is treated as a missing record.
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found.");
    }

    private byte[] transform(int mode, byte[] value) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AESWrap");
        cipher.init(mode, key);
        return cipher.doFinal(value);
    }
}
