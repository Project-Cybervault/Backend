package com.example.demo.securityevent.repository;

import com.example.demo.securityevent.entity.SecurityAlert;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecurityAlertRepository
        extends JpaRepository<SecurityAlert, Long> {}
