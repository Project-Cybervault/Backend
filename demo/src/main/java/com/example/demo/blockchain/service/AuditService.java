package com.example.demo.blockchain.service;

import com.example.demo.blockchain.entity.AuditLog;
import com.example.demo.blockchain.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final BlockchainAuditService blockchain;
    private final AuditLogRepository repo;


    public AuditService(BlockchainAuditService blockchain, AuditLogRepository repo) {
        this.blockchain = blockchain;
        this.repo = repo;
    }
    public void record(String fileHash, String userId, String action) throws Exception {

        System.out.println("AUDIT SERVICE CALLED");

        String txHash = blockchain.auditLog(fileHash, userId, action);

        System.out.println("TX HASH RECEIVED: " + txHash);

        repo.save(new AuditLog(fileHash, userId, action, txHash));

        System.out.println("AUDIT SAVED TO MYSQL");
    }



}
