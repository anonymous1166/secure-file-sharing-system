package com.varad.secure_share.service;

import com.varad.secure_share.dto.FileResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

    String uploadFile(
            MultipartFile file,
            String email)
            throws Exception;

    Resource downloadFile(
            Long fileId,
            String email)
            throws Exception;

    List<FileResponse> getMyFiles(
            String email);

    void deleteFile(
            Long fileId,
            String email)
            throws Exception;

    String generateShareLink(
            Long fileId,
            String email)
            throws Exception;

    Resource downloadSharedFile(
            String token)
            throws Exception;
}