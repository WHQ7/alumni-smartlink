package com.alumni.repository;

import com.alumni.entity.Major;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MajorRepository extends JpaRepository<Major, Long> {

    List<Major> findByActiveTrueOrderByNameAsc();

    List<Major> findByCategoryOrderByNameAsc(String category);

    List<Major> findByCategory(String category);

    boolean existsByName(String name);

    boolean existsByCode(String code);
}
