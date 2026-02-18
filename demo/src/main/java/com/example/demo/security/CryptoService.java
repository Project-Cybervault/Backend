package com.example.demo.security;

import lombok.Getter;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.nio.file.Files;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

@Service
@Getter
public class CryptoService {

    private static final String RSA_PUBLIC_KEY_FILE = "rsa_public.key";
    private static final String RSA_PRIVATE_KEY_FILE = "rsa_private.key";

    private PublicKey rsaPublicKey;
    private PrivateKey rsaPrivateKey;

    // 128-bit GCM auth tag (recommended)
    private static final int GCM_TAG_LENGTH = 128;

    public static class EncryptedData {
        private final byte[] cipherText;
        private final byte[] iv;

        public EncryptedData(byte[] cipherText, byte[] iv) {
            this.cipherText = cipherText;
            this.iv = iv;
        }

        public byte[] getCipherText() {
            return cipherText;
        }

        public byte[] getIv() {
            return iv;
        }
    }

    @PostConstruct
    public void init() throws Exception {
        loadOrGenerateRSAKeys();
    }

    // -------------------------------------------------------
    // RSA KEY HANDLING
    // -------------------------------------------------------

    private void loadOrGenerateRSAKeys() throws Exception {
        File pub = new File(RSA_PUBLIC_KEY_FILE);
        File priv = new File(RSA_PRIVATE_KEY_FILE);

        if (pub.exists() && priv.exists()) {
            byte[] pubBytes = Files.readAllBytes(pub.toPath());
            byte[] privBytes = Files.readAllBytes(priv.toPath());

            KeyFactory factory = KeyFactory.getInstance("RSA");

            rsaPublicKey = factory.generatePublic(new X509EncodedKeySpec(pubBytes));
            rsaPrivateKey = factory.generatePrivate(new PKCS8EncodedKeySpec(privBytes));
            return;
        }

        // otherwise create new pair
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        KeyPair keyPair = gen.generateKeyPair();

        rsaPublicKey = keyPair.getPublic();
        rsaPrivateKey = keyPair.getPrivate();

        Files.write(pub.toPath(), rsaPublicKey.getEncoded());
        Files.write(priv.toPath(), rsaPrivateKey.getEncoded());
    }

    // -------------------------------------------------------
    // AES OPERATIONS
    // -------------------------------------------------------

    public SecretKey generateAESKey() throws Exception {
        KeyGenerator gen = KeyGenerator.getInstance("AES");
        gen.init(256);
        return gen.generateKey();
    }

    public EncryptedData encryptFileBytes(byte[] plain, SecretKey aesKey) throws Exception {
        byte[] iv = SecureRandom.getInstanceStrong().generateSeed(12); // 96-bit IV for GCM

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
        byte[] encrypted = cipher.doFinal(plain);

        return new EncryptedData(encrypted, iv);
    }

    public byte[] decryptFileBytes(EncryptedData encryptedData, SecretKey aesKey) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(
                Cipher.DECRYPT_MODE,
                aesKey,
                new GCMParameterSpec(GCM_TAG_LENGTH, encryptedData.getIv())
        );
        return cipher.doFinal(encryptedData.getCipherText());
    }

    // -------------------------------------------------------
    // RSA WRAPPING/UNWRAPPING OF AES KEYS
    // -------------------------------------------------------

    public String encryptAESKeyWithRSA(SecretKey aesKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, rsaPublicKey);
        byte[] encrypted = cipher.doFinal(aesKey.getEncoded());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    public SecretKey decryptAESKeyWithRSA(String encryptedBase64) throws Exception {
        byte[] encrypted = Base64.getDecoder().decode(encryptedBase64);

        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        cipher.init(Cipher.DECRYPT_MODE, rsaPrivateKey);

        byte[] decoded = cipher.doFinal(encrypted);

        return new SecretKeySpec(decoded, "AES");
    }
}
