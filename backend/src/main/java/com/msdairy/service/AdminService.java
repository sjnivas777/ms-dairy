package com.msdairy.service;

import com.msdairy.dto.Dtos;
import com.msdairy.repository.*;
import com.msdairy.exception.ApiException;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public AdminService(ProductRepository productRepository, UserRepository userRepository,
                        OrderRepository orderRepository, OrderService orderService) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Dtos.DashboardDto dashboard() {
        long totalProducts = productRepository.count();
        long totalCustomers = userRepository.countCustomers();
        long totalOrders = orderRepository.count();
        BigDecimal totalRevenue = orderRepository.revenueSince(LocalDateTime.of(2000,1,1,0,0));
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;
        long pendingOrders = orderRepository.countPending();
        long completedOrders = orderRepository.findAll().stream().filter(o -> "DELIVERED".equals(o.getOrderStatus())).count();
        List<Dtos.OrderDto> recent = orderRepository.findAllByOrderByCreatedAtDesc().stream().limit(5)
                .map(o -> orderService.toDtoPublic(o)).collect(Collectors.toList());
        return Dtos.DashboardDto.builder()
                .totalProducts(totalProducts).totalCustomers(totalCustomers).totalOrders(totalOrders)
                .totalRevenue(totalRevenue).pendingOrders(pendingOrders).completedOrders(completedOrders)
                .recentOrders(recent).build();
    }

    // expose for AdminService use
}
