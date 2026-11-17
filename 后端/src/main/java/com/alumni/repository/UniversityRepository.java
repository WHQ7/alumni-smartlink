package com.alumni.repository;

import com.alumni.entity.University;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UniversityRepository extends JpaRepository<University, Long> {

    List<University> findByActiveTrueOrderByNameAsc();

    List<University> findByProvinceOrderByNameAsc(String province);

    List<University> findByCityOrderByNameAsc(String city);

    boolean existsByName(String name);

    boolean existsByCode(String code);
}
