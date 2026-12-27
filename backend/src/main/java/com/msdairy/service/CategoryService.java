package com.msdairy.service;

import com.msdairy.dto.Dtos;
import com.msdairy.entity.Category;
import com.msdairy.repository.CategoryRepository;
import com.msdairy.exception.ApiException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Dtos.CategoryDto> list() {
        return categoryRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public Dtos.CategoryDto get(Long id) {
        Category c = categoryRepository.findById(id).orElseThrow(() -> new ApiException("Category not found", 404));
        return toDto(c);
    }

    public Dtos.CategoryDto create(Dtos.CategoryDto req) {
        if (categoryRepository.existsByName(req.getName())) throw new ApiException("Category exists");
        Category c = Category.builder().name(req.getName()).slug(toSlug(req.getName())).description(req.getDescription()).imageUrl(req.getImageUrl()).build();
        categoryRepository.save(c);
        return toDto(c);
    }

    public Dtos.CategoryDto update(Long id, Dtos.CategoryDto req) {
        Category c = categoryRepository.findById(id).orElseThrow(() -> new ApiException("Category not found", 404));
        if (req.getName() != null) { c.setName(req.getName()); c.setSlug(toSlug(req.getName())); }
        if (req.getDescription() != null) c.setDescription(req.getDescription());
        if (req.getImageUrl() != null) c.setImageUrl(req.getImageUrl());
        categoryRepository.save(c);
        return toDto(c);
    }

    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) throw new ApiException("Category not found", 404);
        categoryRepository.deleteById(id);
    }

    private String toSlug(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    private Dtos.CategoryDto toDto(Category c) {
        return Dtos.CategoryDto.builder().id(c.getId()).name(c.getName()).slug(c.getSlug())
                .description(c.getDescription()).imageUrl(c.getImageUrl()).build();
    }
}
