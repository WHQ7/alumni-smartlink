package com.alumni.service;

import com.alumni.entity.Major;
import com.alumni.entity.University;
import com.alumni.repository.MajorRepository;
import com.alumni.repository.UniversityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UniversityMajorService {

    private final UniversityRepository universityRepository;
    private final MajorRepository majorRepository;

    public List<University> getAllActiveUniversities() {
        return universityRepository.findByActiveTrueOrderByNameAsc();
    }

    public List<Major> getAllActiveMajors() {
        return majorRepository.findByActiveTrueOrderByNameAsc();
    }

    public List<Major> getMajorsByCategory(String category) {
        return majorRepository.findByCategoryOrderByNameAsc(category);
    }

    public University getUniversityById(Long id) {
        return universityRepository.findById(id).orElse(null);
    }

    public Major getMajorById(Long id) {
        return majorRepository.findById(id).orElse(null);
    }
}
