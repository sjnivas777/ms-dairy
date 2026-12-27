package com.msdairy.controller;

import com.msdairy.dto.Dtos;
import com.msdairy.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {
    private final ReviewService reviewService;
    public ReviewController(ReviewService reviewService) { this.reviewService = reviewService; }

    @GetMapping("/reviews")
    public ResponseEntity<List<Dtos.ReviewDto>> all() { return ResponseEntity.ok(reviewService.listAll()); }

    @GetMapping("/products/{id}/reviews")
    public ResponseEntity<List<Dtos.ReviewDto>> forProduct(@PathVariable Long id) { return ResponseEntity.ok(reviewService.listForProduct(id)); }

    @PostMapping("/reviews")
    public ResponseEntity<Dtos.ReviewDto> create(Authentication auth, @RequestBody Dtos.ReviewRequest req) {
        return ResponseEntity.ok(reviewService.create(auth.getName(), req));
    }
}