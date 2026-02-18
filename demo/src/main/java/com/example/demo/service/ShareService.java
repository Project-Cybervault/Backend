package com.example.demo.service;

import com.example.demo.model.FileShareToken;
import com.example.demo.model.StoredFile;
import com.example.demo.model.User;
import com.example.demo.repository.FileShareTokenRepository;
import com.example.demo.repository.StoredFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.List;


@Service
@RequiredArgsConstructor
public class ShareService {

    private final FileShareTokenRepository shareRepository;
    private final StoredFileRepository storedFileRepository;

    public FileShareToken createShareToken(StoredFile file, User owner, long minutesValid, Integer maxDownloads) {
        String rawToken = UUID.randomUUID().toString().replace("-", "") +
                UUID.randomUUID().toString().replace("-", "");
        LocalDateTime now = LocalDateTime.now();

        FileShareToken token = FileShareToken.builder()
                .token(rawToken)
                .file(file)
                .owner(owner)
                .createdAt(now)
                .expiresAt(minutesValid > 0 ? now.plusMinutes(minutesValid) : now.plusYears(100))
                .maxDownloads(maxDownloads)
                .usedDownloads(0)
                .revoked(false)
                .build();

        return shareRepository.save(token);
    }

    public Optional<FileShareToken> findValidToken(String token) {
        Optional<FileShareToken> maybe = shareRepository.findByToken(token);
        if (maybe.isEmpty()) return Optional.empty();
        FileShareToken t = maybe.get();
        if (t.isRevoked()) return Optional.empty();
        if (t.getExpiresAt() != null && t.getExpiresAt().isBefore(LocalDateTime.now())) return Optional.empty();
        if (t.getMaxDownloads() != null && t.getUsedDownloads() >= t.getMaxDownloads()) return Optional.empty();
        return Optional.of(t);
    }

    public void markUsed(FileShareToken token) {
        token.setUsedDownloads((token.getUsedDownloads() == null ? 0 : token.getUsedDownloads()) + 1);
        shareRepository.save(token);
    }

    public void revoke(String token) {
        shareRepository.findByToken(token).ifPresent(t -> {
            t.setRevoked(true);
            shareRepository.save(t);
        });
    }
    public List<FileShareToken> getAllByOwner(User owner) {
        return shareRepository.findByOwner(owner);
    }

}
