package com.example.demo.blockchain.service;

import java.util.List;
import org.web3j.abi.datatypes.Type;
import com.example.demo.blockchain.contract.AuditLogger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.tx.gas.StaticGasProvider;
import java.math.BigInteger;


@Service
public class BlockchainAuditService {

    private final AuditLogger contract;

    public BlockchainAuditService(
            Web3j web3j,
            @Value("${blockchain.private-key}") String privateKey,
            @Value("${blockchain.contract-address}") String contractAddress
    ) {
        Credentials credentials = Credentials.create(privateKey);

        this.contract = AuditLogger.load(
                contractAddress,
                web3j,
                credentials,
                new DefaultGasProvider()
        );
    }

    // ✅ This matches your existing code
    public String auditLog(String fileHash, String userId, String action) throws Exception {

        System.out.println("AUDIT LOG STARTED");

        TransactionReceipt receipt = contract
                .recordAudit(fileHash, userId, action)
                .send();

        System.out.println("BLOCKCHAIN TX SUCCESS: " + receipt.getTransactionHash());

        return receipt.getTransactionHash();
    }


    // Optional helper wrappers
    public String logUpload(String user, String fileId, String ipAddress) throws Exception {
        return auditLog(fileId, user, "UPLOAD | IP=" + ipAddress);
    }

    public String logDownload(String user, String fileId, String ipAddress) throws Exception {
        return auditLog(fileId, user, "DOWNLOAD | IP=" + ipAddress);
    }
    public String logShare(String user, String fileId, String ipAddress) throws Exception {
        return auditLog(fileId, user, "SHARE | IP=" + ipAddress);
    }


    public boolean verifyAudit(String fileHash, String userId, String action) throws Exception {

        BigInteger count = contract.getLogCount().send();

        for (int i = 0; i < count.intValue(); i++) {

//            var log = contract.getLog(BigInteger.valueOf(i)).send();
//
//            String bcFile = log.component1();
//            String bcUser = log.component2();
//            String bcAction = log.component3();

//            List<Type> log = contract.getLog(BigInteger.valueOf(i)).send();
//
//            String bcFile = (String) log.get(0).getValue();
//            String bcUser = (String) log.get(1).getValue();
//            String bcAction = (String) log.get(2).getValue();

            List<Type> log = contract.getLog(BigInteger.valueOf(i)).send();

            String bcFile = log.get(0).getValue().toString();
            String bcUser = log.get(1).getValue().toString();
            String bcAction = log.get(2).getValue().toString();

            if (bcFile.equals(fileHash)
                    && bcUser.equals(userId)
                    && bcAction.equals(action)) {

                return true;
            }
        }
        return false;
    }
}
