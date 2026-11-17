package com.alumni.repository;

import com.alumni.entity.VerificationRequest;
import com.alumni.entity.enums.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 认证申请数据访问接口
 */
@Repository
public interface VerificationRequestRepository extends JpaRepository<VerificationRequest, Long> {

    /**
     * 根据用户ID查找认证申请列表
     */
    List<VerificationRequest> findByUserId(Long userId);

    /**
     * 根据状态查找认证申请列表
     */
    List<VerificationRequest> findByStatus(VerificationStatus status);

    /**
     * 根据用户ID和状态查找认证申请列表
     */
    List<VerificationRequest> findByUserIdAndStatus(Long userId, VerificationStatus status);

    /**
     * 根据用户ID按创建时间倒序查找认证申请列表
     */
    List<VerificationRequest> findByUserIdOrderByCreatedAtDesc(Long userId);
}
