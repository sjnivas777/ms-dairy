package com.msdairy.repository;

import com.msdairy.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser_IdOrderByCreatedAtDesc(Long userId);
    Optional<Order> findByOrderCode(String code);
    List<Order> findAllByOrderByCreatedAtDesc();
    List<Order> findByOrderStatus(String status);
    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :from")
    long countSince(LocalDateTime from);
    @Query("SELECT COALESCE(SUM(o.totalAmount),0) FROM Order o WHERE o.createdAt >= :from AND o.paymentStatus='PAID'")
    java.math.BigDecimal revenueSince(LocalDateTime from);
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderStatus='PENDING'")
    long countPending();
}
