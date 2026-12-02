package app.jalish.infrastructure;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AuthCryptography {
    private final SecureRandom random = new SecureRandom();
    private final byte[] key;
    private final String keyId;
    public AuthCryptography(@Value("${jalish.auth.outbox-key:}") String encoded,
                            @Value("${jalish.auth.outbox-key-id:local-v1}") String keyId) {
        if (encoded.isBlank()) throw new IllegalStateException("JALISH_OUTBOX_KEY is required");
        this.key=Base64.getDecoder().decode(encoded);
        if (key.length!=32) throw new IllegalStateException("JALISH_OUTBOX_KEY must contain 32 bytes");
        this.keyId=keyId;
    }
    public String keyId() { return keyId; }
    public String token() {
        byte[] bytes=new byte[32]; random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    public byte[] hash(String token) {
        try { return MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)); }
        catch (Exception ex) { throw new IllegalStateException(ex); }
    }
    public Encrypted encrypt(String plaintext, String associatedData) {
        try {
            byte[] nonce=new byte[12]; random.nextBytes(nonce);
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,nonce));
            cipher.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
            return new Encrypted(Base64.getEncoder().encodeToString(nonce),
                    Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8))));
        } catch (Exception ex) { throw new IllegalStateException("Outbox encryption failed",ex); }
    }
    public String decrypt(Encrypted value, String associatedData) {
        try {
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE,new SecretKeySpec(key,"AES"),
                    new GCMParameterSpec(128,Base64.getDecoder().decode(value.nonce())));
            cipher.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
            return new String(cipher.doFinal(Base64.getDecoder().decode(value.ciphertext())),StandardCharsets.UTF_8);
        } catch (Exception ex) { throw new IllegalStateException("Outbox decryption failed",ex); }
    }
    public record Encrypted(String nonce,String ciphertext) { @Override public String toString() { return "Encrypted[redacted]"; } }
}
