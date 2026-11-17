package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.entity.Category;
import com.alumni.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Slf4j
public class CategoryController {

    private final CategoryRepository categoryRepository;

    @GetMapping
    public ResponseEntity<Result<List<Category>>> getAllCategories() {
        log.info("获取所有分类");
        List<Category> categories = categoryRepository.findAll();
        return ResponseEntity.ok(Result.success(categories));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result<Category>> getCategoryById(@PathVariable Long id) {
        log.info("获取分类: {}", id);
        return categoryRepository.findById(id)
                .map(category -> ResponseEntity.ok(Result.success(category)))
                .orElse(ResponseEntity.notFound().build());
    }
}
