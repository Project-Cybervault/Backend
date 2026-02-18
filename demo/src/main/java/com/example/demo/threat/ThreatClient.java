package com.example.demo.threat;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class ThreatClient {


    private final RestTemplate rest = new RestTemplate();

//    public ThreatResponse analyze(String user, String action, String ip) {
//
//        Map<String, String> payload = Map.of(
//                "user", user,
//                "action", action,
//                "ip", ip
//        );
//
//        return rest.postForObject(
//                "http://localhost:5001/analyze",
//                payload,
//                ThreatResponse.class
//        );
//    }
public ThreatResponse analyze(String user, String action, String ip) {

    System.out.println("TEST CALL TO PYTHON");
    System.out.println(">>> Sending to Python: " + user + " " + action + " " + ip);

    Map<String, String> payload = Map.of(
            "user", user,
            "action", action,
            "ip", ip
    );

    ThreatResponse response = rest.postForObject(
            "http://localhost:5001/analyze",
            payload,
            ThreatResponse.class
    );

    System.out.println("<<< Python replied: " + response.risk_score);

    return response;
}



}
