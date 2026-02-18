package com.example.demo.securityevent;

import com.example.demo.securityevent.entity.SecurityAlert;
import com.example.demo.securityevent.repository.SecurityAlertRepository;
import org.springframework.stereotype.Service;

@Service
public class SecurityAlertService {

    private final SecurityAlertRepository repo;

    public SecurityAlertService(SecurityAlertRepository repo) {
        this.repo = repo;
    }

    public void alert(
            String user,
            double score,
            String reason,
            String ip) {

        System.err.println(
                "🚨 SECURITY ALERT 🚨 " +
                        user + " | score=" + score +
                        " | " + reason
        );

        repo.save(new SecurityAlert(
                user,
                score,
                reason,
                ip
        ));
    }
}

