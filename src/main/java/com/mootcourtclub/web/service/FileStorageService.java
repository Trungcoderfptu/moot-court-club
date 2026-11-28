package com.mootcourtclub.web.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Hop dong luu tru tep hinh anh linh hoat (Strategy Pattern: Local Disk / Cloudinary).
 */
public interface FileStorageService {

    String upload(MultipartFile file, String subFolder);

    void delete(String filePath);
}
