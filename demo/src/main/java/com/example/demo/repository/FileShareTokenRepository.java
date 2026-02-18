package com.example.demo.repository;

import com.example.demo.model.FileShareToken;
import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FileShareTokenRepository extends JpaRepository<FileShareToken, Long> {

    Optional<FileShareToken> findByToken(String token);

    List<FileShareToken> findByOwner(User owner);
}
