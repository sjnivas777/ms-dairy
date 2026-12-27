package com.msdairy.controller;

import com.msdairy.dto.Dtos;
import com.msdairy.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {
    private final OrderService orderService;
    private final com.msdairy.service.FileStorageService fileStorageService;

    public OrderController(OrderService orderService, com.msdairy.service.FileStorageService fileStorageService) {
        this.orderService = orderService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/orders")
    public ResponseEntity<Dtos.OrderDto> checkout(Authentication auth, @RequestBody Dtos.CheckoutRequest req) {
        return ResponseEntity.ok(orderService.checkout(auth.getName(), req));
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Dtos.OrderDto>> myOrders(Authentication auth) {
        return ResponseEntity.ok(orderService.myOrders(auth.getName()));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Dtos.OrderDto> get(Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrder(auth.getName(), id, false));
    }

    @PostMapping("/orders/{id}/cancel")
    public ResponseEntity<?> cancel(Authentication auth, @PathVariable Long id) {
        orderService.cancelByCustomer(auth.getName(), id);
        return ResponseEntity.ok(java.util.Map.of("success", true));
    }

    @PostMapping("/orders/{id}/payment-screenshot")
    public ResponseEntity<Dtos.OrderDto> uploadScreenshot(Authentication auth, @PathVariable Long id,
                                                         @RequestParam("file") MultipartFile file) {
        String url = fileStorageService.store(file, "payments");
        return ResponseEntity.ok(orderService.uploadScreenshot(auth.getName(), id, url));
    }
}
