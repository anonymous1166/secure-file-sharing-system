package com.varad.secure_share.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileResponse {

    private Long id;
    private String fileName;
    private Long size;
    private LocalDateTime uploadedAt;
}