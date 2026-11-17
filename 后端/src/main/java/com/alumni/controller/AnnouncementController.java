package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.entity.Announcement;
import com.alumni.service.AdminService;
import com.alumni.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/announcements")
@RequiredArgsConstructor
@Slf4j
public class AnnouncementController {

    private final AnnouncementService announcementService;
    private final AdminService adminService;

    @GetMapping
    public ResponseEntity<Result<List<Announcement>>> getAnnouncements() {
        log.info("获取公告列表");
        List<Announcement> announcements = announcementService.getActiveAnnouncements();
        return ResponseEntity.ok(Result.success(announcements));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result<Announcement>> getAnnouncement(@PathVariable Long id) {
        log.info("获取公告: {}", id);
        Announcement announcement = announcementService.getAnnouncementById(id);
        return ResponseEntity.ok(Result.success(announcement));
    }

    @PostMapping
    public ResponseEntity<Result<Announcement>> createAnnouncement(
            @AuthenticationPrincipal Long userId,
            @RequestBody Announcement announcement) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        log.info("创建公告: userId={}", userId);
        Announcement created = announcementService.createAnnouncement(announcement, userId);
        return ResponseEntity.ok(Result.success(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Result<Announcement>> updateAnnouncement(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody Announcement announcement) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        log.info("更新公告: id={}, userId={}", id, userId);
        Announcement updated = announcementService.updateAnnouncement(id, announcement);
        return ResponseEntity.ok(Result.success(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> deleteAnnouncement(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        log.info("删除公告: id={}, userId={}", id, userId);
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.ok(Result.success(null));
    }
}
