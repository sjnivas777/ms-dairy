package com.msdairy.controller;

import com.msdairy.dto.Dtos;
import com.msdairy.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) { this.productService = productService; }

    @GetMapping("/products")
    public ResponseEntity<List<Dtos.ProductDto>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(productService.list(search, categoryId, category, sort, page, size));
    }

    @GetMapping("/products/featured")
    public ResponseEntity<List<Dtos.ProductDto>> featured() { return ResponseEntity.ok(productService.featured()); }

    @GetMapping("/products/best-sellers")
    public ResponseEntity<List<Dtos.ProductDto>> bestSellers() { return ResponseEntity.ok(productService.bestSellers()); }

    @GetMapping("/products/{id}")
    public ResponseEntity<Dtos.ProductDto> get(@PathVariable Long id) { return ResponseEntity.ok(productService.get(id)); }
}
