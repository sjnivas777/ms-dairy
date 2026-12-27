package com.msdairy.service;

import com.msdairy.dto.Dtos;
import com.msdairy.entity.Review;
import com.msdairy.entity.User;
import com.msdairy.repository.ReviewRepository;
import com.msdairy.repository.UserRepository;
import com.msdairy.repository.ProductRepository;
import com.msdairy.exception.ApiException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public ReviewService(ReviewRepository reviewRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Dtos.ReviewDto> listForProduct(Long productId) {
        return reviewRepository.findByProduct_IdOrderByCreatedAtDesc(productId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Dtos.ReviewDto> listAll() {
        return reviewRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @org.springframework.transaction.annotation.Transactional
    public Dtos.ReviewDto create(String email, Dtos.ReviewRequest req) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        if (req.getProductId() == null) throw new ApiException("Product is required");
        var product = productRepository.findById(req.getProductId()).orElseThrow(() -> new ApiException("Product not found"));
        Integer rating = req.getRating();
        if (rating == null || rating < 1 || rating > 5) throw new ApiException("Rating must be 1 to 5");
        String comment = req.getComment();
        if (comment == null || comment.isBlank()) throw new ApiException("Comment is required");
        Review r = Review.builder().user(u).product(product).rating(rating).comment(comment.trim()).build();
        return toDto(reviewRepository.save(r));
    }

    private Dtos.ReviewDto toDto(Review r) {
        return Dtos.ReviewDto.builder()
                .id(r.getId())
                .userId(r.getUser() != null ? r.getUser().getId() : null)
                .userName(r.getUser() != null ? r.getUser().getFullName() : null)
                .productId(r.getProduct() != null ? r.getProduct().getId() : null)
                .productName(r.getProduct() != null ? r.getProduct().getName() : null)
                .rating(r.getRating())
                .comment(r.getComment())
                .createdAt(r.getCreatedAt())
                .build();
    }
}