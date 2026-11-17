package com.alumni.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.*;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class UploadServletConfig {

    private final UploadPathConfig uploadPathConfig;

    @Bean
    public ServletRegistrationBean<UploadServlet> uploadServlet() {
        ServletRegistrationBean<UploadServlet> registration = new ServletRegistrationBean<>(
                new UploadServlet(uploadPathConfig),
                "/uploads/*"
        );
        registration.setLoadOnStartup(1);
        registration.setName("uploadServlet");
        log.info("注册 UploadServlet 处理 /uploads/* 请求");
        return registration;
    }

    public static class UploadServlet extends HttpServlet {
        
        private final UploadPathConfig uploadPathConfig;
        
        public UploadServlet(UploadPathConfig uploadPathConfig) {
            this.uploadPathConfig = uploadPathConfig;
        }

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.isEmpty() || "/".equals(pathInfo)) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid file path");
                return;
            }

            String filename = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
            Path filePath = Paths.get(uploadPathConfig.getUploadAbsolutePath(), filename);

            log.info("UploadServlet 处理请求: {} -> {}", filename, filePath);

            if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
                log.warn("文件不存在: {}", filePath);
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found");
                return;
            }

            String contentType = getContentType(filename);
            resp.setContentType(contentType);
            resp.setContentLengthLong(Files.size(filePath));
            resp.setHeader("Cache-Control", "public, max-age=2592000");
            resp.setHeader("Access-Control-Allow-Origin", "*");

            Files.copy(filePath, resp.getOutputStream());
            resp.getOutputStream().flush();
            log.info("文件返回成功: {}", filename);
        }

        private String getContentType(String filename) {
            if (filename == null || !filename.contains(".")) {
                return "application/octet-stream";
            }
            String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
            switch (extension) {
                case "jpg":
                case "jpeg":
                    return "image/jpeg";
                case "png":
                    return "image/png";
                case "gif":
                    return "image/gif";
                case "webp":
                    return "image/webp";
                case "svg":
                    return "image/svg+xml";
                case "ico":
                    return "image/x-icon";
                case "pdf":
                    return "application/pdf";
                default:
                    return "application/octet-stream";
            }
        }
    }
}
