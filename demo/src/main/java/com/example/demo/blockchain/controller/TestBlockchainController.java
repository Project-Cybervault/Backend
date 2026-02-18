package com.example.demo.blockchain.controller;

import com.example.demo.blockchain.service.BlockchainAuditService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestBlockchainController {

    private final BlockchainAuditService blockchain;

    public TestBlockchainController(BlockchainAuditService blockchain) {
        this.blockchain = blockchain;
    }

    @GetMapping("/test-chain")
    public String test() throws Exception {
        blockchain.auditLog("hash123", "user1", "TEST");
        return "Blockchain Write Success";
    }
}
