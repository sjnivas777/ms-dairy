package com.msdairy.service;

import com.msdairy.dto.Dtos;
import com.msdairy.repository.OrderRepository;
import com.msdairy.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public ReportService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    public Dtos.ReportDto summary(String period) {
        LocalDateTime from;
        String label;
        if ("daily".equalsIgnoreCase(period)) { from = LocalDate.now().atStartOfDay(); label = "Today"; }
        else if ("monthly".equalsIgnoreCase(period)) { from = LocalDate.now().withDayOfMonth(1).atStartOfDay(); label = "This Month"; }
        else { from = LocalDateTime.of(2000,1,1,0,0); label = "All Time"; }
        long totalOrders = orderRepository.countSince(from);
        BigDecimal totalRevenue = orderRepository.revenueSince(from);
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;
        List<Dtos.ProductSales> best = new ArrayList<>();
        for (Object[] row : productRepository.topSelling()) {
            best.add(Dtos.ProductSales.builder().productName(String.valueOf(row[0]))
                    .quantitySold(row[1] == null ? 0 : ((Number) row[1]).longValue()).revenue(BigDecimal.ZERO).build());
        }
        if (best.size() > 5) best = best.subList(0, 5);
        return Dtos.ReportDto.builder().period(label).totalOrders(totalOrders)
                .totalRevenue(totalRevenue).bestSelling(best).build();
    }
}
