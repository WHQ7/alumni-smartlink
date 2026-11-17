package com.alumni.repository;

import com.alumni.entity.Connection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户连接数据访问接口
 */
@Repository
public interface ConnectionRepository extends JpaRepository<Connection, Long> {

    /**
     * 查找两个用户之间的连接
     */
    @Query("SELECT c FROM Connection c WHERE (c.userIdMin = :userId1 AND c.userIdMax = :userId2) OR (c.userIdMin = :userId2 AND c.userIdMax = :userId1)")
    Optional<Connection> findConnectionBetweenUsers(@Param("userId1") Integer userId1, @Param("userId2") Integer userId2);
}
