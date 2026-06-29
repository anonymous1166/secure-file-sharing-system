package com.varad.secure_share.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "files")
public class FileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String encryptedFileName;

    private Long size;

    private String filePath;

    private String encryptionKey;

    private LocalDateTime uploadedAt;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    public FileEntity() {
    }

    public FileEntity(Long id, String fileName, String encryptedFileName, Long size, String filePath, String encryptionKey, LocalDateTime uploadedAt, User owner) {
        this.id = id;
        this.fileName = fileName;
        this.encryptedFileName = encryptedFileName;
        this.size = size;
        this.filePath = filePath;
        this.encryptionKey = encryptionKey;
        this.uploadedAt = uploadedAt;
        this.owner = owner;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getEncryptedFileName() {
        return encryptedFileName;
    }

    public void setEncryptedFileName(String encryptedFileName) {
        this.encryptedFileName = encryptedFileName;
    }

    public Long getSize() {
        return size;
    }

    public void setSize(Long size) {
        this.size = size;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getEncryptionKey() {
        return encryptionKey;
    }

    public void setEncryptionKey(String encryptionKey) {
        this.encryptionKey = encryptionKey;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }
}
