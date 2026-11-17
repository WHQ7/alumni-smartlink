package com.alumni.repository;

import com.alumni.entity.User;
import com.alumni.entity.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问接口
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);

    /**
     * 根据手机号查找用户
     */
    Optional<User> findByPhone(String phone);

    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 根据状态查找用户列表
     */
    List<User> findByStatus(UserStatus status);

    /**
     * 根据学院查找用户列表
     */
    List<User> findByCollege(String college);

    /**
     * 根据毕业年份查找用户列表
     */
    List<User> findByGraduationYear(Integer year);

    /**
     * 根据学院和毕业年份查找用户列表
     */
    @org.springframework.data.jpa.repository.Query("SELECT u FROM User u WHERE u.college = :college AND u.graduationYear = :year")
    List<User> findByCollegeAndGraduationYear(@org.springframework.data.repository.query.Param("college") String college, 
                                               @org.springframework.data.repository.query.Param("year") Integer year);
}
