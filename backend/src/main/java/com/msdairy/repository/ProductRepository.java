package com.msdairy.repository;

import com.msdairy.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    List<Product> findByFeaturedTrueAndStatus(String status);
    List<Product> findTop8ByStatusOrderByCreatedAtDesc(String status);
    @Query("SELECT p FROM Product p WHERE p.status='ACTIVE' ORDER BY p.createdAt DESC")
    List<Product> findLatestActive();
    long countByStatus(String status);
    @Query("SELECT oi.productName, SUM(oi.quantity) as qty FROM OrderItem oi GROUP BY oi.productName ORDER BY qty DESC")
    List<Object[]> topSelling();
}
