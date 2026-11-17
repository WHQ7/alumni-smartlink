package com.alumni.repository;

import com.alumni.entity.Match;
import com.alumni.entity.enums.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 匹配记录数据访问接口
 */
@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {

    /**
     * 根据需求用户ID查找匹配列表
     */
    List<Match> findByDemandUserId(Long userId);

    /**
     * 根据供给用户ID查找匹配列表
     */
    List<Match> findBySupplyUserId(Long userId);

    /**
     * 根据状态查找匹配列表
     */
    List<Match> findByStatus(MatchStatus status);

    /**
     * 根据用户ID查找所有相关匹配（作为需求方或供给方）
     */
    @Query("SELECT m FROM Match m WHERE m.demandUserId = :userId OR m.supplyUserId = :userId ORDER BY m.createdAt DESC")
    List<Match> findByUserId(@Param("userId") Long userId);
}
