package com.alumni.repository;

import com.alumni.entity.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户偏好数据访问接口
 */
@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference, Long> {

    /**
     * 根据用户ID查找偏好设置
     */
    Optional<UserPreference> findByUserId(Long userId);
}
