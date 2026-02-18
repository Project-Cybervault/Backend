// src/main/java/com/example/demo/service/FileStorageService.java
package com.example.demo.service;

import com.example.demo.model.FileVersion;
import com.example.demo.model.StoredFile;
import com.example.demo.model.User;
import com.example.demo.repository.FileVersionRepository;
import com.example.demo.repository.StoredFileRepository;
import com.example.demo.security.CryptoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.SecretKey;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final StoredFileRepository storedFileRepository;
    private final FileVersionRepository fileVersionRepository;
    private final CryptoService cryptoService;

    public StoredFile storeEncrypted(MultipartFile file, User owner) throws Exception {
        byte[] plainBytes = file.getBytes();

        // 1) compute SHA-256 on plaintext
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(plainBytes);
        String sha256 = bytesToHex(hashBytes);

        // 2) AES encrypt the file (GCM)
        SecretKey aesKey = cryptoService.generateAESKey();
        CryptoService.EncryptedData encryptedData = cryptoService.encryptFileBytes(plainBytes, aesKey);

        // 3) RSA encrypt the AES key
        String encryptedAesKeyBase64 = cryptoService.encryptAESKeyWithRSA(aesKey);
        String ivBase64 = Base64.getEncoder().encodeToString(encryptedData.getIv());

        // 4) create StoredFile entity storing encrypted bytes in DB
        String storedFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

        StoredFile storedFile = StoredFile.builder()
                .originalFileName(file.getOriginalFilename())
                .storedFileName(storedFileName)
                .storageKey(null) // not using path now
                .encryptedAesKey(encryptedAesKeyBase64)
                .ivBase64(ivBase64)
                .size(file.getSize())
                .sha256Hash(sha256)
                .uploadedAt(LocalDateTime.now())
                .encryptedBytes(encryptedData.getCipherText()) // store bytes in DB
                .owner(owner)
                .build();

        storedFileRepository.save(storedFile);

        // 5) record version
        long versions = fileVersionRepository.countByFile(storedFile);
        FileVersion version = FileVersion.builder()
                .file(storedFile)
                .versionNumber((int) (versions + 1))
                .storageKey(null) // optional
                .sha256Hash(sha256)
                .size(file.getSize())
                .uploadedAt(LocalDateTime.now())
                .build();
        fileVersionRepository.save(version);

        return storedFile;
    }

    public byte[] loadDecrypted(Long id) throws Exception {
        StoredFile storedFile = storedFileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));

        byte[] encryptedBytes = storedFile.getEncryptedBytes();
        if (encryptedBytes == null || encryptedBytes.length == 0) {
            throw new RuntimeException("Encrypted bytes missing in DB for file id " + id);
        }

        // decrypt AES key
        SecretKey aesKey = cryptoService.decryptAESKeyWithRSA(storedFile.getEncryptedAesKey());

        byte[] iv = Base64.getDecoder().decode(storedFile.getIvBase64());
        CryptoService.EncryptedData encryptedData = new CryptoService.EncryptedData(encryptedBytes, iv);

        byte[] decrypted = cryptoService.decryptFileBytes(encryptedData, aesKey);

        // integrity check
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String recalculated = bytesToHex(digest.digest(decrypted));
        if (!recalculated.equalsIgnoreCase(storedFile.getSha256Hash())) {
            throw new IllegalStateException("File integrity check failed (hash mismatch)");
        }

        return decrypted;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
