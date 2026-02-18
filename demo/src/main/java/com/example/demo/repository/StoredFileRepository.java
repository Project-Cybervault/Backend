// src/main/java/com/example/demo/repository/StoredFileRepository.java
package com.example.demo.repository;

import com.example.demo.model.StoredFile;
import com.example.demo.service.FileStorageService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {
}
