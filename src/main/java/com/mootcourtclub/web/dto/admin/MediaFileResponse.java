package com.mootcourtclub.web.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaFileResponse {

    private Integer id;
    private String fileName;
    private String filePath;
    private String mimeType;
    private Long fileSize;
    private String uploadedByUsername;
    private LocalDateTime createdAt;
}
