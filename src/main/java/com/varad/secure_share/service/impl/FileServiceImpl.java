package com.varad.secure_share.service.impl;

import com.varad.secure_share.entity.FileEntity;
import com.varad.secure_share.entity.ShareToken;
import com.varad.secure_share.entity.User;
import com.varad.secure_share.repository.FileRepository;
import com.varad.secure_share.repository.ShareTokenRepository;
import com.varad.secure_share.repository.UserRepository;
import com.varad.secure_share.service.FileService;
import com.varad.secure_share.util.AESUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import com.varad.secure_share.dto.FileResponse;
import java.util.List;
import java.util.stream.Collectors;


import javax.crypto.SecretKey;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final ShareTokenRepository shareTokenRepository;
    private final String uploadDir;
    private final String baseUrl;

    public FileServiceImpl(
            FileRepository fileRepository,
            UserRepository userRepository,
            ShareTokenRepository shareTokenRepository,
            @Value("${app.upload-dir}") String uploadDir,
            @Value("${app.base-url}") String baseUrl) {
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
        this.shareTokenRepository = shareTokenRepository;
        this.uploadDir = uploadDir;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    @Override
    public String generateShareLink(
            Long fileId,
            String email)
            throws Exception {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        FileEntity file = fileRepository.findById(fileId)
                .orElseThrow(() ->
                        new RuntimeException("File not found"));

        if (!file.getOwner().getId()
                .equals(user.getId())) {
            throw new RuntimeException(
                    "Unauthorized");
        }

        String token = UUID.randomUUID().toString();

        ShareToken shareToken =
                ShareToken.builder()
                        .token(token)
                        .file(file)
                        .expiryTime(
                                LocalDateTime.now()
                                        .plusHours(24))
                        .build();

        shareTokenRepository.save(shareToken);

        return baseUrl + "/api/share/" + token;
    }

    @Override
    public Resource downloadSharedFile(
            String token)
            throws Exception {

        ShareToken shareToken =
                shareTokenRepository.findByToken(token)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid token"));

        if (shareToken.getExpiryTime()
                .isBefore(LocalDateTime.now())) {
            throw new RuntimeException(
                    "Link expired");
        }

        FileEntity file =
                shareToken.getFile();

        byte[] encryptedData =
                Files.readAllBytes(
                        Paths.get(
                                file.getFilePath()));

        SecretKey secretKey =
                AESUtil.stringToKey(
                        file.getEncryptionKey());

        byte[] decryptedData =
                AESUtil.decrypt(
                        encryptedData,
                        secretKey);

        Path tempFile =
                Files.createTempFile(
                        "shared-",
                        file.getFileName());

        Files.write(tempFile,
                decryptedData);

        return new UrlResource(
                tempFile.toUri());
    }

    @Override
    public Resource downloadFile(
            Long fileId,
            String email)
            throws Exception {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        FileEntity fileEntity =
                fileRepository.findById(fileId)
                        .orElseThrow(() ->
                                new RuntimeException("File not found"));

        if (!fileEntity.getOwner().getId()
                .equals(user.getId())) {
            throw new RuntimeException(
                    "Access denied");
        }

        byte[] encryptedData =
                Files.readAllBytes(
                        Paths.get(
                                fileEntity.getFilePath()));

        SecretKey secretKey =
                AESUtil.stringToKey(
                        fileEntity.getEncryptionKey());

        byte[] decryptedData =
                AESUtil.decrypt(
                        encryptedData,
                        secretKey);

        Path tempFile =
                Files.createTempFile(
                        "download-",
                        fileEntity.getFileName());

        Files.write(tempFile,
                decryptedData);

        return new UrlResource(
                tempFile.toUri());
    }

    @Override
    public void deleteFile(
            Long fileId,
            String email)
            throws Exception {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        FileEntity file = fileRepository.findById(fileId)
                .orElseThrow(() ->
                        new RuntimeException("File not found"));

        if (!file.getOwner().getId()
                .equals(user.getId())) {
            throw new RuntimeException(
                    "You are not authorized to delete this file.");
        }

        Path path = Paths.get(
                file.getFilePath());

        Files.deleteIfExists(path);

        fileRepository.delete(file);
    }

    @Override
    public List<FileResponse> getMyFiles(
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return fileRepository.findByOwner(user)
                .stream()
                .map(file -> new FileResponse(
                        file.getId(),
                        file.getFileName(),
                        file.getSize(),
                        file.getUploadedAt()))
                .collect(Collectors.toList());
    }

    @Override
    public String uploadFile(MultipartFile file,
                             String email) throws Exception {

        if (file.isEmpty()) {
            throw new RuntimeException("Please select a file.");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Files.createDirectories(Paths.get(uploadDir));

        SecretKey secretKey = AESUtil.generateKey();

        byte[] encryptedData =
                AESUtil.encrypt(file.getBytes(), secretKey);

        String encryptedFileName =
                UUID.randomUUID() + ".enc";

        Path filePath = Paths.get(
                uploadDir,
                encryptedFileName
        );

        Files.write(
                filePath,
                encryptedData,
                StandardOpenOption.CREATE
        );

        FileEntity fileEntity = new FileEntity();
        fileEntity.setFileName(file.getOriginalFilename());
        fileEntity.setEncryptedFileName(encryptedFileName);
        fileEntity.setFilePath(filePath.toString());
        fileEntity.setSize(file.getSize());
        fileEntity.setEncryptionKey(
                AESUtil.keyToString(secretKey));
        fileEntity.setUploadedAt(LocalDateTime.now());
        fileEntity.setOwner(user);

        fileRepository.save(fileEntity);

        return "File uploaded successfully.";
    }
}
