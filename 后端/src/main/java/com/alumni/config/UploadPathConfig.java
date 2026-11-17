package com.alumni.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@Slf4j
public class UploadPathConfig {

    @Value("${upload.path:./uploads}")
    private String configuredUploadPath;

    private Path uploadDirectory;

    @PostConstruct
    public void init() {
        try {
            log.info("开始初始化上传目录，配置路径: {}", configuredUploadPath);
            
            File baseDir = getBaseDirectory();
            log.info("基础目录: {}", baseDir.getAbsolutePath());
            
            Path tempPath;
            if (configuredUploadPath.startsWith("./") || configuredUploadPath.startsWith(".\\") || !Paths.get(configuredUploadPath).isAbsolute()) {
                String relativePath = configuredUploadPath;
                if (relativePath.startsWith("./")) {
                    relativePath = relativePath.substring(2);
                }
                tempPath = Paths.get(baseDir.getAbsolutePath(), relativePath).normalize();
            } else {
                tempPath = Paths.get(configuredUploadPath).normalize();
            }
            
            if (!Files.exists(tempPath)) {
                Files.createDirectories(tempPath);
                log.info("创建上传目录: {}", tempPath);
            }
            
            this.uploadDirectory = tempPath;
            
            log.info("上传目录配置成功: configuredPath={}, baseDir={}, finalPath={}", 
                    configuredUploadPath, baseDir.getAbsolutePath(), uploadDirectory.toAbsolutePath());
        } catch (Exception e) {
            log.error("初始化上传目录失败: {}", e.getMessage(), e);
            this.uploadDirectory = Paths.get(System.getProperty("user.dir"), "uploads").normalize();
            log.warn("使用默认上传目录: {}", this.uploadDirectory.toAbsolutePath());
        }
    }

    private File getBaseDirectory() {
        try {
            String codeSourcePath = getClass().getProtectionDomain().getCodeSource().getLocation().toURI().getPath();
            
            if (codeSourcePath.contains("target/classes") || codeSourcePath.contains("target\\classes")) {
                log.info("检测到本地开发环境，使用项目根目录");
                return new File(System.getProperty("user.dir"));
            }
            
            File file = new File(codeSourcePath);
            if (file.isFile()) {
                return file.getParentFile();
            }
            return file;
        } catch (Exception e) {
            log.warn("无法获取代码目录，使用当前工作目录: {}", e.getMessage());
            return new File(System.getProperty("user.dir"));
        }
    }

    public Path getUploadDirectory() {
        if (uploadDirectory == null) {
            init();
        }
        return uploadDirectory;
    }

    public String getUploadAbsolutePath() {
        if (uploadDirectory == null) {
            init();
        }
        return uploadDirectory != null ? uploadDirectory.toAbsolutePath().toString() : 
                Paths.get(System.getProperty("user.dir"), "uploads").toAbsolutePath().toString();
    }
}
