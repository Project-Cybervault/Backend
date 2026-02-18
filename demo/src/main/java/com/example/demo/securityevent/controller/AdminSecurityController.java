package com.example.demo.securityevent.controller;

import com.example.demo.securityevent.entity.SecurityAlert;
import com.example.demo.securityevent.repository.SecurityAlertRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/security")
public class AdminSecurityController {


    private final SecurityAlertRepository repo;

    public AdminSecurityController(
            SecurityAlertRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/alerts")
    public List<SecurityAlert> alerts() {
        return repo.findAll();
    }
}

