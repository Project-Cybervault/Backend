package com.example.demo.blockchain.contract;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.*;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.Contract;
import org.web3j.tx.gas.ContractGasProvider;

public class AuditLogger extends Contract {

    protected AuditLogger(String contractAddress,
                          Web3j web3j,
                          Credentials credentials,
                          ContractGasProvider gasProvider) {
        super("", contractAddress, web3j, credentials, gasProvider);
    }

    public static AuditLogger load(String contractAddress,
                                   Web3j web3j,
                                   Credentials credentials,
                                   ContractGasProvider gasProvider) {
        return new AuditLogger(contractAddress, web3j, credentials, gasProvider);
    }

    // WRITE FUNCTION
    public RemoteFunctionCall<TransactionReceipt> recordAudit(
            String fileHash,
            String userId,
            String action) {

        final Function function = new Function(
                "recordAudit",
                Arrays.asList(
                        new Utf8String(fileHash),
                        new Utf8String(userId),
                        new Utf8String(action)),
                Collections.emptyList());

        return executeRemoteCallTransaction(function);
    }

    // READ COUNT
    public RemoteFunctionCall<BigInteger> getLogCount() {

        final Function function = new Function(
                "getLogCount",
                Collections.emptyList(),
                Arrays.asList(new TypeReference<Uint256>() {}));

        return executeRemoteCallSingleValueReturn(
                function,
                BigInteger.class);
    }

    // READ LOG
    public RemoteFunctionCall<List<Type>> getLog(BigInteger index) {

        final Function function = new Function(
                "getLog",
                Arrays.asList(new Uint256(index)),
                Arrays.asList(
                        new TypeReference<Utf8String>() {},
                        new TypeReference<Utf8String>() {},
                        new TypeReference<Utf8String>() {},
                        new TypeReference<Uint256>() {}));

        return executeRemoteCallMultipleValueReturn(function);
    }
}
