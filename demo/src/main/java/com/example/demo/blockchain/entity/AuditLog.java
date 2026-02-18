package com.example.demo.blockchain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import java.time.Instant;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileHash;
    private String userId;
    private String action;
    private String blockchainTx;

    private Instant timestamp = Instant.now();

    public AuditLog() {}

    public AuditLog(String fileHash, String userId, String action, String blockchainTx) {
        this.fileHash = fileHash;
        this.userId = userId;
        this.action = action;
        this.blockchainTx = blockchainTx;
    }
    public Long getId() {
        return id;
    }

    public String getFileHash() {
        return fileHash;
    }

    public String getUserId() {
        return userId;
    }

    public String getAction() {
        return action;
    }

    public String getBlockchainTx() {
        return blockchainTx;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
