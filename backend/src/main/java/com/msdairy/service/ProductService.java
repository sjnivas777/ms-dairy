package com.msdairy.service;

import com.msdairy.dto.Dtos;
import com.msdairy.entity.Category;
import com.msdairy.entity.Product;
import com.msdairy.repository.CategoryRepository;
import com.msdairy.repository.ProductRepository;
import com.msdairy.exception.ApiException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Dtos.ProductDto> list(String search, Long categoryId, String categorySlug, String sort, Integer page, Integer size) {
        Specification<Product> spec = (root, q, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("status"), "ACTIVE"));
            if (search != null && !search.isBlank()) {
                String like = "%" + search.toLowerCase() + "%";
                ps.add(cb.or(cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("description")), like)));
            }
            if (categoryId != null) ps.add(cb.equal(root.get("category").get("id"), categoryId));
            if (categorySlug != null && !categorySlug.isBlank()) ps.add(cb.equal(root.get("category").get("slug"), categorySlug));
            return cb.and(ps.toArray(new Predicate[0]));
        };
        Sort srt = Sort.by(Sort.Direction.DESC, "createdAt");
        if ("priceAsc".equals(sort)) srt = Sort.by(Sort.Direction.ASC, "price");
        else if ("priceDesc".equals(sort)) srt = Sort.by(Sort.Direction.DESC, "price");
        else if ("name".equals(sort)) srt = Sort.by(Sort.Direction.ASC, "name");
        Page<Product> pg = productRepository.findAll(spec, PageRequest.of(page == null ? 0 : page, size == null ? 100 : size, srt));
        return pg.getContent().stream().map(this::toDto).collect(Collectors.toList());
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Dtos.ProductDto get(Long id) {
        Product p = productRepository.findById(id).orElseThrow(() -> new ApiException("Product not found", 404));
        return toDto(p);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Dtos.ProductDto> featured() {
        return productRepository.findByFeaturedTrueAndStatus("ACTIVE").stream().map(this::toDto).collect(Collectors.toList());
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Dtos.ProductDto> bestSellers() {
        // fallback: latest 8 active products
        return productRepository.findTop8ByStatusOrderByCreatedAtDesc("ACTIVE").stream().map(this::toDto).collect(Collectors.toList());
    }

    // ---- Admin ----
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Dtos.ProductDto> adminList() {
        return productRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public Dtos.ProductDto create(Dtos.ProductRequest req) {
        Category cat = categoryRepository.findById(req.getCategoryId()).orElseThrow(() -> new ApiException("Category not found"));
        Product p = Product.builder()
                .name(req.getName())
                .description(req.getDescription())
                .category(cat)
                .quantity(req.getQuantity())
                .weight(req.getWeight())
                .price(req.getPrice())
                .discountPrice(req.getDiscountPrice())
                .stock(req.getStock() == null ? 0 : req.getStock())
                .status(req.getStatus() == null ? "ACTIVE" : req.getStatus())
                .featured(req.getFeatured() != null && req.getFeatured())
                .build();
        productRepository.save(p);
        return toDto(p);
    }

    @Transactional
    public Dtos.ProductDto update(Long id, Dtos.ProductRequest req) {
        Product p = productRepository.findById(id).orElseThrow(() -> new ApiException("Product not found", 404));
        if (req.getName() != null) p.setName(req.getName());
        if (req.getDescription() != null) p.setDescription(req.getDescription());
        if (req.getCategoryId() != null) {
            Category cat = categoryRepository.findById(req.getCategoryId()).orElseThrow(() -> new ApiException("Category not found"));
            p.setCategory(cat);
        }
        if (req.getQuantity() != null) p.setQuantity(req.getQuantity());
        if (req.getWeight() != null) p.setWeight(req.getWeight());
        if (req.getPrice() != null) p.setPrice(req.getPrice());
        if (req.getDiscountPrice() != null) p.setDiscountPrice(req.getDiscountPrice());
        if (req.getStock() != null) p.setStock(req.getStock());
        if (req.getStatus() != null) p.setStatus(req.getStatus());
        if (req.getFeatured() != null) p.setFeatured(req.getFeatured());
        productRepository.save(p);
        return toDto(p);
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) throw new ApiException("Product not found", 404);
        productRepository.deleteById(id);
    }

    @Transactional
    public void updateImage(Long id, String imageUrl) {
        Product p = productRepository.findById(id).orElseThrow(() -> new ApiException("Product not found", 404));
        p.setImageUrl(imageUrl);
        productRepository.save(p);
    }

    private Dtos.ProductDto toDto(Product p) {
        return Dtos.ProductDto.builder()
                .id(p.getId())
                .name(p.getName())
                .description(p.getDescription())
                .category(Dtos.CategoryDto.builder().id(p.getCategory().getId()).name(p.getCategory().getName())
                        .slug(p.getCategory().getSlug()).description(p.getCategory().getDescription())
                        .imageUrl(p.getCategory().getImageUrl()).build())
                .quantity(p.getQuantity())
                .weight(p.getWeight())
                .price(p.getPrice())
                .discountPrice(p.getDiscountPrice())
                .stock(p.getStock())
                .status(p.getStatus())
                .featured(p.isFeatured())
                .imageUrl(p.getImageUrl())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
