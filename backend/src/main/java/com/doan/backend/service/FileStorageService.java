package com.doan.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_SIZE_BYTES = 5L * 1024 * 1024; // 5MB
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "pdf");
    private static final Set<String> ALLOWED_FOLDERS = Set.of("avatars", "drivers", "posts", "deliveries", "disputes", "misc");

    public String storeFile(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Tệp tải lên không được để trống!");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new RuntimeException("Dung lượng tệp vượt quá giới hạn 5MB!");
        }

        String safeFolder = (folder == null || folder.isBlank()) ? "misc" : folder.trim().toLowerCase();
        if (!ALLOWED_FOLDERS.contains(safeFolder)) {
            throw new RuntimeException("Thư mục lưu trữ không hợp lệ: " + safeFolder);
        }

        String originalName = file.getOriginalFilename();
        String ext = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new RuntimeException("Chỉ chấp nhận tệp định dạng JPG, PNG hoặc PDF!");
        }

        String fileName = UUID.randomUUID() + "." + ext;
        Path targetDir = Paths.get("uploads", safeFolder).toAbsolutePath().normalize();
        try {
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Không thể lưu tệp: " + e.getMessage());
        }

        return "/uploads/" + safeFolder + "/" + fileName;
    }

    private String extractExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}
