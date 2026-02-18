package com.example.demo.blockchain.controller;

import com.example.demo.blockchain.entity.AuditLog;
import com.example.demo.blockchain.repository.AuditLogRepository;
import com.example.demo.blockchain.service.BlockchainAuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/audit")
public class AuditVerificationController {

    private final AuditLogRepository repo;
    private final BlockchainAuditService blockchain;

    public AuditVerificationController(
            AuditLogRepository repo,
            BlockchainAuditService blockchain
    ) {
        this.repo = repo;
        this.blockchain = blockchain;
    }

    @GetMapping("/verify/{id}")
    public ResponseEntity<?> verify(@PathVariable Long id) throws Exception {

        AuditLog log = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit not found"));

        boolean valid = blockchain.verifyAudit(
                log.getFileHash(),
                log.getUserId(),
                log.getAction()
        );

        if (valid) {
            return ResponseEntity.ok("VALID: Audit matches blockchain");
        } else {
            return ResponseEntity.ok("TAMPERED: Audit mismatch detected");
        }
    }
}
