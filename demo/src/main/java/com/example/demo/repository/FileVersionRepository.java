// src/main/java/com/example/demo/repository/FileVersionRepository.java
package com.example.demo.repository;

import com.example.demo.model.FileVersion;
import com.example.demo.model.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface FileVersionRepository extends JpaRepository<FileVersion, Long> {
    List<FileVersion> findByFileOrderByVersionNumberDesc(StoredFile file);
    long countByFile(StoredFile file);
}
