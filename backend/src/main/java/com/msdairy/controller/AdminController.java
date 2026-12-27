package com.msdairy.controller;

import com.msdairy.dto.Dtos;
import com.msdairy.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final OrderService orderService;
    private final UserService userService;
    private final PaymentSettingsService paymentSettingsService;
    private final FileStorageService fileStorageService;
    private final ReportService reportService;

    public AdminController(AdminService adminService, ProductService productService, CategoryService categoryService,
                           OrderService orderService, UserService userService, PaymentSettingsService paymentSettingsService,
                           FileStorageService fileStorageService, ReportService reportService) {
        this.adminService = adminService;
        this.productService = productService;
        this.categoryService = categoryService;
        this.orderService = orderService;
        this.userService = userService;
        this.paymentSettingsService = paymentSettingsService;
        this.fileStorageService = fileStorageService;
        this.reportService = reportService;
    }

    // Dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<Dtos.DashboardDto> dashboard() { return ResponseEntity.ok(adminService.dashboard()); }

    // Products
    @GetMapping("/products")
    public ResponseEntity<List<Dtos.ProductDto>> products() { return ResponseEntity.ok(productService.adminList()); }

    @PostMapping("/products")
    public ResponseEntity<Dtos.ProductDto> createProduct(@RequestBody Dtos.ProductRequest req) { return ResponseEntity.ok(productService.create(req)); }

    @PutMapping("/products/{id}")
    public ResponseEntity<Dtos.ProductDto> updateProduct(@PathVariable Long id, @RequestBody Dtos.ProductRequest req) { return ResponseEntity.ok(productService.update(id, req)); }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) { productService.delete(id); return ResponseEntity.ok(Map.of("success", true)); }

    @PostMapping("/products/{id}/image")
    public ResponseEntity<Dtos.ProductDto> uploadProductImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        String url = fileStorageService.store(file, "products");
        productService.updateImage(id, url);
        return ResponseEntity.ok(productService.get(id));
    }

    // Categories
    @GetMapping("/categories")
    public ResponseEntity<List<Dtos.CategoryDto>> categories() { return ResponseEntity.ok(categoryService.list()); }

    @PostMapping("/categories")
    public ResponseEntity<Dtos.CategoryDto> createCategory(@RequestBody Dtos.CategoryDto req) { return ResponseEntity.ok(categoryService.create(req)); }

    @PutMapping("/categories/{id}")
    public ResponseEntity<Dtos.CategoryDto> updateCategory(@PathVariable Long id, @RequestBody Dtos.CategoryDto req) { return ResponseEntity.ok(categoryService.update(id, req)); }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) { categoryService.delete(id); return ResponseEntity.ok(Map.of("success", true)); }

    // Orders
    @GetMapping("/orders")
    public ResponseEntity<List<Dtos.OrderDto>> orders(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(orderService.adminListOrders(status));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Dtos.OrderDto> order(@PathVariable Long id) { return ResponseEntity.ok(orderService.getOrder(null, id, true)); }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Dtos.OrderDto> updateStatus(@PathVariable Long id, @RequestBody Dtos.StatusUpdateRequest req) {
        return ResponseEntity.ok(orderService.updateStatus(id, req.getStatus()));
    }

    @PutMapping("/orders/{id}/accept")
    public ResponseEntity<Dtos.OrderDto> accept(@PathVariable Long id) { return ResponseEntity.ok(orderService.accept(id)); }

    @PutMapping("/orders/{id}/reject")
    public ResponseEntity<Dtos.OrderDto> reject(@PathVariable Long id) { return ResponseEntity.ok(orderService.reject(id)); }

    // Payments
    @PutMapping("/payments/{id}/verify")
    public ResponseEntity<Dtos.OrderDto> verifyPayment(@PathVariable Long id, @RequestBody Dtos.PaymentVerifyRequest req) {
        return ResponseEntity.ok(orderService.verifyPayment(id, req.getStatus(), req.getTransactionRef()));
    }

    // Customers
    @GetMapping("/customers")
    public ResponseEntity<List<Dtos.CustomerDto>> customers() { return ResponseEntity.ok(userService.listCustomers()); }

    @GetMapping("/customers/{id}")
    public ResponseEntity<Dtos.CustomerDto> customer(@PathVariable Long id) { return ResponseEntity.ok(userService.getCustomer(id)); }

    @PutMapping("/customers/{id}/block")
    public ResponseEntity<Dtos.CustomerDto> block(@PathVariable Long id, @RequestBody Map<String,Boolean> body) {
        return ResponseEntity.ok(userService.setBlocked(id, body.getOrDefault("blocked", true)));
    }

    // Locations
    @GetMapping("/locations")
    public ResponseEntity<List<Dtos.LocationDto>> locations() { return ResponseEntity.ok(orderService.locations()); }

    // Payment settings
    @GetMapping("/payment-settings")
    public ResponseEntity<Dtos.PaymentSettingsDto> paymentSettings() { return ResponseEntity.ok(paymentSettingsService.get()); }

    @PutMapping("/payment-settings")
    public ResponseEntity<Dtos.PaymentSettingsDto> updatePaymentSettings(@RequestBody Dtos.PaymentSettingsDto req) {
        return ResponseEntity.ok(paymentSettingsService.update(req));
    }

    @PostMapping("/payment-settings/qr")
    public ResponseEntity<Dtos.PaymentSettingsDto> uploadQr(@RequestParam(required = false) MultipartFile file,
                                                          @RequestParam(required = false) String upiId,
                                                          @RequestParam(required = false) String instructions,
                                                          @RequestParam(required = false) Boolean codEnabled) {
        String url = (file != null && !file.isEmpty()) ? fileStorageService.store(file, "qr") : null;
        return ResponseEntity.ok(paymentSettingsService.updateQr(url, upiId, instructions, codEnabled));
    }

    // Reports
    @GetMapping("/reports/summary")
    public ResponseEntity<Dtos.ReportDto> reportSummary(@RequestParam(defaultValue = "daily") String period) {
        return ResponseEntity.ok(reportService.summary(period));
    }

    // Export (CSV simple)
    @GetMapping("/reports/export")
    public ResponseEntity<String> exportReport(@RequestParam(defaultValue = "csv") String format) {
        // Simple CSV export of orders
        StringBuilder sb = new StringBuilder();
        sb.append("OrderCode,Customer,Total,PaymentStatus,OrderStatus,CreatedAt\n");
        for (Dtos.OrderDto o : orderService.adminListOrders("ALL")) {
            sb.append(o.getOrderCode()).append(",").append(o.getCustomerName()).append(",")
              .append(o.getTotalAmount()).append(",").append(o.getPaymentStatus()).append(",")
              .append(o.getOrderStatus()).append(",").append(o.getCreatedAt()).append("\n");
        }
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=orders.csv")
                .header("Content-Type", "text/csv")
                .body(sb.toString());
    }
}
