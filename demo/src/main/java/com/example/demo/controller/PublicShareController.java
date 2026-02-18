package com.example.demo.controller;

import com.example.demo.blockchain.service.BlockchainAuditService;
import com.example.demo.model.FileShareToken;
import com.example.demo.service.FileStorageService;
import com.example.demo.service.ShareService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/share")
public class PublicShareController {

    private final ShareService shareService;
    private final FileStorageService fileStorageService;
    private final BlockchainAuditService blockchainAuditService;

    @GetMapping("/{token}")
    public ResponseEntity<?> publicDownload(@PathVariable String token, HttpServletRequest request) {
        var maybe = shareService.findValidToken(token);
        if (maybe.isEmpty()) {
            return ResponseEntity.status(HttpStatus.GONE).body("Link expired or invalid");
        }

        FileShareToken share = maybe.get();

        try {
            // load and decrypt file bytes
            byte[] data = fileStorageService.loadDecrypted(share.getFile().getId());

            // increment used downloads
            shareService.markUsed(share);

            // non-blocking blockchain log
            try {
                String ownerTag = "SHARE:" + (share.getOwner() != null ? share.getOwner().getUsername() : "unknown");
                blockchainAuditService.logDownload(ownerTag, share.getFile().getId().toString(), request.getRemoteAddr());
            } catch (Exception ex) {
                System.err.println("Blockchain log failed for share download: " + ex.getMessage());
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + share.getFile().getOriginalFileName() + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);

        } catch (IllegalStateException ise) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File integrity check failed");
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Download failed");
        }
    }
}
