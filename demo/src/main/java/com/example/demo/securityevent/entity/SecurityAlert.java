package com.example.demo.securityevent.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
public class SecurityAlert {
    @Id
    @GeneratedValue
    private Long id;

    private String user;
    private double riskScore;
    private String reason;
    private String ip;
    private Instant timestamp = Instant.now();

    public SecurityAlert() {}

    public SecurityAlert(
            String user,
            double riskScore,
            String reason,
            String ip) {

        this.user = user;
        this.riskScore = riskScore;
        this.reason = reason;
        this.ip = ip;
    }
}
