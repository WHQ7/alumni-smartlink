package com.alumni.service;

import com.alumni.entity.Announcement;
import com.alumni.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    public List<Announcement> getActiveAnnouncements() {
        log.info("获取有效公告列表");
        return announcementRepository.findActiveAnnouncements(LocalDateTime.now());
    }

    public List<Announcement> getAllAnnouncements() {
        log.info("获取所有公告列表");
        return announcementRepository.findByActiveTrueOrderBySortOrderAscCreatedAtDesc();
    }

    public Announcement getAnnouncementById(Long id) {
        log.info("获取公告详情: {}", id);
        return announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("公告不存在"));
    }

    @Transactional
    public Announcement createAnnouncement(Announcement announcement, Long createdBy) {
        log.info("创建公告: {}", announcement.getTitle());
        announcement.setCreatedBy(createdBy);
        announcement.setCreatedAt(LocalDateTime.now());
        announcement.setUpdatedAt(LocalDateTime.now());
        if (announcement.getActive() == null) {
            announcement.setActive(true);
        }
        if (announcement.getSortOrder() == null) {
            announcement.setSortOrder(0);
        }
        return announcementRepository.save(announcement);
    }

    @Transactional
    public Announcement updateAnnouncement(Long id, Announcement announcement) {
        log.info("更新公告: {}", id);
        Announcement existing = getAnnouncementById(id);
        existing.setTitle(announcement.getTitle());
        existing.setContent(announcement.getContent());
        existing.setType(announcement.getType());
        existing.setActive(announcement.getActive());
        existing.setStartTime(announcement.getStartTime());
        existing.setEndTime(announcement.getEndTime());
        existing.setSortOrder(announcement.getSortOrder());
        existing.setUpdatedAt(LocalDateTime.now());
        return announcementRepository.save(existing);
    }

    @Transactional
    public void deleteAnnouncement(Long id) {
        log.info("删除公告: {}", id);
        announcementRepository.deleteById(id);
    }
}
