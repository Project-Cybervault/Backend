package com.example.demo.securityevent;

import com.example.demo.threat.ThreatClient;
import com.example.demo.securityevent.SecurityAlertService;
import com.example.demo.threat.ThreatResponse;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SecurityEventService {

    private final ThreatClient threatClient;
    private final SecurityAlertService securityAlertService ;

    public SecurityEventService(ThreatClient threatClient, SecurityAlertService securityAlertService) {
        this.threatClient = threatClient;
        this.securityAlertService = securityAlertService;
    }

    private final ConcurrentHashMap<String, Long> lockedUsers =
            new ConcurrentHashMap<>();

    private static final long LOCK_DURATION =
            5 * 60 * 1000; // 5 minutes

    public ThreatResponse record(String user, String action, String ip) {

        System.out.println("[SECURITY EVENT] " + user + " " + action);
        long now = System.currentTimeMillis();
        lockedUsers.entrySet().removeIf(
                entry -> System.currentTimeMillis() > entry.getValue()
        );

        if (lockedUsers.containsKey(user)) {
            long unlockTime = lockedUsers.get(user);

            if (now < unlockTime) {
                ThreatResponse locked = new ThreatResponse();
                locked.block = true;
                locked.risk_score = 1.0;
                locked.reason = "Account temporarily locked";

                return locked;
            } else {
                lockedUsers.remove(user);
            }

        }


        ThreatResponse threat =
                threatClient.analyze(user, action, ip);

        System.out.println("[RISK] " +
                threat.risk_score + " " + threat.reason);

        if (threat.block) {
            lockedUsers.put(
                    user,
                    System.currentTimeMillis() + LOCK_DURATION
            );
            securityAlertService.alert(user, threat.risk_score, threat.reason,ip);
        }

        return threat;
    }

}

