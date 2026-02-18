// src/main/java/com/example/demo/model/StoredFile.java
package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "files")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StoredFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String originalFileName;
    private String storedFileName;   // still useful as friendly name or version label

    // If you were storing path before, you can keep storageKey but not required
    private String storageKey;

    // Encrypted AES key (RSA wrapped); use TEXT to avoid truncation
    @Lob
    @Column(columnDefinition = "TEXT")
    private String encryptedAesKey;

    @Column(length = 512)
    private String ivBase64;

    private long size;

    // integrity
    @Column(length = 64)
    private String sha256Hash;

    private LocalDateTime uploadedAt;

    // actual encrypted file bytes in DB
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] encryptedBytes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @OneToMany(mappedBy = "file", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FileVersion> versions;
}
