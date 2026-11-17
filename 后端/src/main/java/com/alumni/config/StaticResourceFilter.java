package com.alumni.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@Order(-200)
@RequiredArgsConstructor
@Slf4j
public class StaticResourceFilter implements Filter {

    private final UploadPathConfig uploadPathConfig;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("StaticResourceFilter 初始化完成");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        
        log.debug("StaticResourceFilter: requestURI={}, contextPath={}", requestURI, contextPath);
        
        String pathToCheck = requestURI;
        if (contextPath != null && !contextPath.isEmpty() && requestURI.startsWith(contextPath)) {
            pathToCheck = requestURI.substring(contextPath.length());
        }
        
        if (pathToCheck.startsWith("/uploads/")) {
            String filename = pathToCheck.substring("/uploads/".length());
            Path filePath = Paths.get(uploadPathConfig.getUploadAbsolutePath(), filename);
            
            log.info("静态资源请求: {} -> {}", pathToCheck, filePath);
            
            if (Files.exists(filePath) && Files.isRegularFile(filePath)) {
                String contentType = getContentType(filename);
                
                httpResponse.setContentType(contentType);
                httpResponse.setContentLengthLong(Files.size(filePath));
                httpResponse.setHeader("Cache-Control", "public, max-age=2592000");
                httpResponse.setHeader("Access-Control-Allow-Origin", "*");
                
                Files.copy(filePath, httpResponse.getOutputStream());
                httpResponse.getOutputStream().flush();
                log.info("静态资源返回成功: {}", filename);
                return;
            } else {
                log.warn("静态资源不存在: {}", filePath);
            }
        }
        
        chain.doFilter(request, response);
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
