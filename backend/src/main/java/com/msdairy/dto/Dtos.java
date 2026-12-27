package com.msdairy.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Dtos {
    // ---- Category ----
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CategoryDto {
        private Long id;
        private String name;
        private String slug;
        private String description;
        private String imageUrl;
    }

    // ---- Product ----
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ProductDto {
        private Long id;
        private String name;
        private String description;
        private CategoryDto category;
        private String quantity;
        private String weight;
        private BigDecimal price;
        private BigDecimal discountPrice;
        private Integer stock;
        private String status;
        private boolean featured;
        private String imageUrl;
        private LocalDateTime createdAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ProductRequest {
        private String name;
        private String description;
        private Long categoryId;
        private String quantity;
        private String weight;
        private BigDecimal price;
        private BigDecimal discountPrice;
        private Integer stock;
        private String status;
        private Boolean featured;
    }

    // ---- Cart ----
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CartItemDto {
        private Long id;
        private Long productId;
        private String productName;
        private String imageUrl;
        private BigDecimal price;
        private BigDecimal discountPrice;
        private Integer quantity;
        private BigDecimal subtotal;
        private Integer stock;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CartDto {
        private Long id;
        private List<CartItemDto> items;
        private BigDecimal subtotal;
        private BigDecimal deliveryCharge;
        private BigDecimal total;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CartItemRequest {
        private Long productId;
        private Integer quantity;
    }

    // ---- Order ----
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderItemDto {
        private Long id;
        private Long productId;
        private String productName;
        private String imageUrl;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderDto {
        private Long id;
        private String orderCode;
        private Long paymentId;
        private Long userId;
        private String customerName;
        private String customerEmail;
        private String customerPhone;
        private BigDecimal subtotal;
        private BigDecimal deliveryCharge;
        private BigDecimal totalAmount;
        private String paymentMethod;
        private String paymentStatus;
        private String orderStatus;
        private LocalDate deliveryDate;
        private String deliveryTime;
        private String deliveryAddress;
        private Double latitude;
        private Double longitude;
        private boolean locationShared;
        private List<OrderItemDto> items;
        private String paymentScreenshotUrl;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CheckoutRequest {
        private String deliveryAddress;
        private String city;
        private String state;
        private String pincode;
        private LocalDate deliveryDate;
        private String deliveryTime;
        private String paymentMethod; // UPI or COD
        private Double latitude;
        private Double longitude;
        private boolean shareLocation;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class StatusUpdateRequest {
        private String status;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class PaymentVerifyRequest {
        private String status; // PAID / REJECTED
        private String transactionRef;
    }

    // ---- Customer ----
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CustomerDto {
        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private String address;
        private boolean blocked;
        private LocalDateTime createdAt;
        private long orderCount;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ProfileUpdateRequest {
        private String fullName;
        private String phone;
        private String address;
    }

    // ---- Payment settings ----
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaymentSettingsDto {
        private Long id;
        private String upiId;
        private String qrImageUrl;
        private String instructions;
        private boolean codEnabled;
    }

    // ---- Dashboard ----
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DashboardDto {
        private long totalProducts;
        private long totalCustomers;
        private long totalOrders;
        private BigDecimal totalRevenue;
        private long pendingOrders;
        private long completedOrders;
        private List<OrderDto> recentOrders;
    }

    // ---- Report ----
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReportDto {
        private String period;
        private long totalOrders;
        private BigDecimal totalRevenue;
        private List<ProductSales> bestSelling;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ProductSales {
        private String productName;
        private long quantitySold;
        private BigDecimal revenue;
    }

    // ---- Review ----
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ReviewRequest {
        private Long productId;
        private Integer rating;
        private String comment;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReviewDto {
        private Long id;
        private Long userId;
        private String userName;
        private Long productId;
        private String productName;
        private Integer rating;
        private String comment;
        private LocalDateTime createdAt;
    }

    // ---- Location ----
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LocationDto {
        private Long orderId;
        private String orderCode;
        private String customerName;
        private String customerPhone;
        private String deliveryAddress;
        private String orderStatus;
        private Double latitude;
        private Double longitude;
        private LocalDateTime createdAt;
    }
}
