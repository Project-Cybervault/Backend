// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract AuditLogger {

    struct AuditEvent {
        string fileHash;
        string userId;
        string action;
        uint256 timestamp;
    }

    AuditEvent[] public logs;

    function recordAudit(
        string memory fileHash,
        string memory userId,
        string memory action
    ) public {
        logs.push(AuditEvent(fileHash, userId, action, block.timestamp));
    }

    // ✅ NEW: Read total logs count
    function getLogCount() public view returns (uint) {
        return logs.length;
    }

    // ✅ NEW: Read a specific log
    function getLog(uint index)
    public
    view
    returns (
        string memory,
        string memory,
        string memory,
        uint256
    )
    {
        AuditEvent memory log = logs[index];
        return (
            log.fileHash,
            log.userId,
            log.action,
            log.timestamp
        );
    }
}
