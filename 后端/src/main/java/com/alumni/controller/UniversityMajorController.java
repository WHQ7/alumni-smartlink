package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.entity.Major;
import com.alumni.entity.University;
import com.alumni.service.UniversityMajorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/universities-majors")
@RequiredArgsConstructor
@Slf4j
public class UniversityMajorController {

    private final UniversityMajorService universityMajorService;

    @GetMapping("/universities")
    public ResponseEntity<Result<List<University>>> getAllUniversities() {
        List<University> universities = universityMajorService.getAllActiveUniversities();
        return ResponseEntity.ok(Result.success(universities));
    }

    @GetMapping("/majors")
    public ResponseEntity<Result<List<Major>>> getAllMajors() {
        List<Major> majors = universityMajorService.getAllActiveMajors();
        return ResponseEntity.ok(Result.success(majors));
    }

    @GetMapping("/majors/category/{category}")
    public ResponseEntity<Result<List<Major>>> getMajorsByCategory(@PathVariable String category) {
        List<Major> majors = universityMajorService.getMajorsByCategory(category);
        return ResponseEntity.ok(Result.success(majors));
    }
}
