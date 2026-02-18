package com.example.demo.controller;

import com.example.demo.blockchain.service.BlockchainAuditService;
import com.example.demo.model.FileShareToken;
import com.example.demo.model.StoredFile;
import com.example.demo.model.User;
import com.example.demo.repository.StoredFileRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.FileStorageService;
import com.example.demo.service.ShareService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/files")
public class ShareController {

    private final ShareService shareService;
    private final StoredFileRepository storedFileRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final BlockchainAuditService blockchainAuditService;

    // Create a share token (owner-only)
    @PostMapping("/{id}/share")
    public ResponseEntity<?> createShare(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1440") long minutesValid, // default 1 day
            @RequestParam(required = false) Integer maxDownloads,
            Authentication authentication) {

        String username = authentication.getName();
        User owner = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        StoredFile file = storedFileRepository.findById(id).orElseThrow(() -> new RuntimeException("File not found"));

        if (!file.getOwner().getId().equals(owner.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not owner");
        }

        FileShareToken token = shareService.createShareToken(file, owner, minutesValid, maxDownloads);

        // Non-blocking blockchain log
        try {
            blockchainAuditService.auditLog(username, file.getId().toString(), "SHARE_TOKEN_CREATED");
        } catch (Exception e) {
            System.err.println("Blockchain share log failed: " + e.getMessage());
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("link", "/api/share/" + token.getToken()); // frontend will build absolute URL
        resp.put("token", token.getToken());
        resp.put("expiresAt", token.getExpiresAt());
        resp.put("maxDownloads", token.getMaxDownloads());

        return ResponseEntity.ok(resp);
    }

    // List share tokens owned by the authenticated user
    @GetMapping("/shares")
    public ResponseEntity<List<FileShareToken>> listMyShares(Authentication authentication) {
        String username = authentication.getName();
        User owner = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        List<FileShareToken> tokens = shareService.getAllByOwner(owner);
        return ResponseEntity.ok(tokens);
    }

    // Revoke a token (owner)
    @PostMapping("/shares/{token}/revoke")
    public ResponseEntity<?> revokeToken(@PathVariable String token, Authentication authentication) {
        String username = authentication.getName();
        User owner = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));

        // quick ownership check: ensure token belongs to user
        shareService.findValidToken(token).ifPresentOrElse(share -> {
            if (!share.getOwner().getId().equals(owner.getId())) {
                throw new RuntimeException("Not owner");
            }
        }, () -> { /* if not found we still allow revoke to be idempotent */ });

        shareService.revoke(token);
        return ResponseEntity.ok(Map.of("revoked", true));
    }
}
