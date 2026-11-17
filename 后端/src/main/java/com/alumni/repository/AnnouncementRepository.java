package com.alumni.repository;

import com.alumni.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @Query("SELECT a FROM Announcement a WHERE a.active = true AND (a.startTime IS NULL OR a.startTime <= :now) AND (a.endTime IS NULL OR a.endTime >= :now) ORDER BY a.sortOrder ASC, a.createdAt DESC")
    List<Announcement> findActiveAnnouncements(LocalDateTime now);

    List<Announcement> findByActiveTrueOrderBySortOrderAscCreatedAtDesc();
}
