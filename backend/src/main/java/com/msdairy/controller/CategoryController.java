package com.msdairy.controller;

import com.msdairy.dto.Dtos;
import com.msdairy.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CategoryController {
    private final CategoryService categoryService;
    public CategoryController(CategoryService categoryService) { this.categoryService = categoryService; }

    @GetMapping("/categories")
    public ResponseEntity<List<Dtos.CategoryDto>> list() { return ResponseEntity.ok(categoryService.list()); }

    @GetMapping("/categories/{id}")
    public ResponseEntity<Dtos.CategoryDto> get(@PathVariable Long id) { return ResponseEntity.ok(categoryService.get(id)); }
}
