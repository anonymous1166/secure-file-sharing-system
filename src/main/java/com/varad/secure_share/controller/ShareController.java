package com.varad.secure_share.controller;

import com.varad.secure_share.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/share")
@RequiredArgsConstructor
public class ShareController {

    private final FileService fileService;

    @PostMapping("/{id}")
    public String generateLink(
            @PathVariable Long id,
            Authentication authentication)
            throws Exception {

        return fileService.generateShareLink(
                id,
                authentication.getName());
    }

    @GetMapping("/{token}")
    public ResponseEntity<Resource> download(
            @PathVariable String token)
            throws Exception {

        Resource resource =
                fileService.downloadSharedFile(
                        token);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment")
                .body(resource);
    }
}