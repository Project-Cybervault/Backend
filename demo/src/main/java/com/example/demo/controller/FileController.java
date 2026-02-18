package com.example.demo.controller;

import com.example.demo.securityevent.SecurityEventService;
import com.example.demo.threat.ThreatClient;
import com.example.demo.blockchain.service.AuditService;
import com.example.demo.blockchain.service.BlockchainAuditService;
import com.example.demo.model.StoredFile;
import com.example.demo.repository.StoredFileRepository;
import com.example.demo.service.FileStorageService;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.threat.ThreatClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;



@RestController
@RequiredArgsConstructor
@RequestMapping("/api/files")
public class FileController {

    private final FileStorageService fileStorageService;
    private final StoredFileRepository storedFileRepository; // <-- ADD THIS
    private final UserRepository userRepository;
    //private final BlockchainAuditService blockchainAuditService;
    private final AuditService auditService;
    private final ThreatClient threatClient;
    private final SecurityEventService securityEventService;

    @Autowired
    public FileController(
            AuditService auditService,
            FileStorageService fileStorageService,
            StoredFileRepository storedFileRepository,
            UserRepository userRepository, ThreatClient threatClient1, SecurityEventService securityEventService
    ) {

        this.auditService = auditService;
        this.fileStorageService = fileStorageService;
        this.storedFileRepository = storedFileRepository;
        this.userRepository = userRepository;
        this.threatClient = threatClient1;
        this.securityEventService = securityEventService;
        System.out.println("ThreatClient = " + threatClient);
    }



    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(
            @PathVariable Long id,
            Authentication authentication,
            HttpServletRequest request
    ) throws Exception {

        System.out.println("DOWNLOAD HIT");

        String username = (authentication != null) ? authentication.getName() : null;
        System.out.println("AUTH USERNAME = " + username);

        StoredFile storedFile = storedFileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));

        System.out.println("FILE OWNER = " + storedFile.getOwner().getUsername());

        if (username == null || !storedFile.getOwner().getUsername().equals(username)) {
            System.out.println("FORBIDDEN — OWNER MISMATCH");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        byte[] data = fileStorageService.loadDecrypted(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + storedFile.getOriginalFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }


    @PostMapping("/upload")
    public ResponseEntity<?> upload(
            @RequestParam("file") MultipartFile file,
            Authentication authentication,
            HttpServletRequest request
    ) throws Exception {

        System.out.println("UPLOAD HIT");

        String username = authentication.getName();
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        System.out.println("Calling threat engine...");

        var threat = securityEventService.record(
                username,
                "UPLOAD",
                request.getRemoteAddr()
        );

        System.out.println("Threat score: " + threat.risk_score +
                " reason: " + threat.reason);

        if (threat.block) {
            return ResponseEntity
                    .status(403)
                    .body("Blocked: " + threat.reason);
        }


        StoredFile saved = fileStorageService.storeEncrypted(file, owner);

        System.out.println("FILE SAVED BY = " + owner.getUsername());

        try {
            auditService.record(saved.getId().toString(), username, "UPLOAD | IP=" + request.getRemoteAddr());
        } catch (Exception e) {
            System.err.println("Audit logging failed, continuing upload...");
            e.printStackTrace();
        }
        return ResponseEntity.ok(saved);
    }


    // other endpoints...
}
