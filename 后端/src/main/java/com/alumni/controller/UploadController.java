package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.config.UploadPathConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
@Slf4j
public class UploadController {

    private final UploadPathConfig uploadPathConfig;

    @PostMapping
    public ResponseEntity<Result<Map<String, String>>> uploadFile(
            @RequestParam("file") MultipartFile file) {
        
        log.info("上传文件: originalFilename={}, size={}", 
                file.getOriginalFilename(), file.getSize());

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Result.error(400, "文件不能为空"));
        }

        try {
            Path uploadDir = uploadPathConfig.getUploadDirectory();
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
                log.info("创建上传目录: {}", uploadDir);
            }

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString() + extension;

            Path filePath = uploadDir.resolve(newFilename);
            file.transferTo(filePath.toFile());

            String fileUrl = "/uploads/" + newFilename;
            Map<String, String> data = new HashMap<>();
            data.put("url", fileUrl);
            data.put("filename", newFilename);
            data.put("originalFilename", originalFilename);

            log.info("文件上传成功: url={}, path={}", fileUrl, filePath);
            return ResponseEntity.ok(Result.success("上传成功", data));

        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Result.error(500, "文件上传失败: " + e.getMessage()));
        }
    }

    @PostMapping("/image")
    public ResponseEntity<Result<Map<String, String>>> uploadImage(
            @RequestParam("file") MultipartFile file) {
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest()
                    .body(Result.error(400, "只能上传图片文件"));
        }

        return uploadFile(file);
    }
}
