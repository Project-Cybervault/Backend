const AuditLogger = artifacts.require("AuditLogger");

module.exports = function (deployer) {
    deployer.deploy(AuditLogger);
};
