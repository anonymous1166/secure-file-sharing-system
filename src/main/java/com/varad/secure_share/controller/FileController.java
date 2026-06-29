package com.varad.secure_share.controller;

import com.varad.secure_share.service.FileService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import com.varad.secure_share.dto.FileResponse;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFile(
            @PathVariable Long id,
            Authentication authentication)
            throws Exception {

        fileService.deleteFile(
                id,
                authentication.getName());

        return ResponseEntity.ok(
                "File deleted successfully.");
    }

    @GetMapping("/my-files")
    public List<FileResponse> myFiles(
            Authentication authentication) {

        return fileService.getMyFiles(
                authentication.getName());
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(
            @PathVariable Long id,
            Authentication authentication)
            throws Exception {

        Resource resource =
                fileService.downloadFile(
                        id,
                        authentication.getName());

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + resource.getFilename()
                                + "\"")
                .body(resource);
    }

    @PostMapping("/upload")
    public String upload(
            @RequestParam("file")
            MultipartFile file,
            Authentication authentication)
            throws Exception {

        return fileService.uploadFile(
                file,
                authentication.getName()
        );
    }
}
