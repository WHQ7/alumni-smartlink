package com.alumni.repository;

import com.alumni.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 交易记录数据访问接口
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * 根据用户ID查找交易记录列表
     */
    List<Transaction> findByUserId(Long userId);

    /**
     * 根据帖子ID查找交易记录列表
     */
    List<Transaction> findByPostId(Long postId);
}
