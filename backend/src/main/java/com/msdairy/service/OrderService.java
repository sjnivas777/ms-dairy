package com.msdairy.service;

import com.msdairy.dto.Dtos;
import com.msdairy.entity.*;
import com.msdairy.repository.*;
import com.msdairy.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentSettingsRepository paymentSettingsRepository;
    private final DeliveryAddressRepository deliveryAddressRepository;
    private final BigDecimal deliveryCharge;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                        CartRepository cartRepository, CartItemRepository cartItemRepository,
                        ProductRepository productRepository, UserRepository userRepository,
                        PaymentRepository paymentRepository, PaymentSettingsRepository paymentSettingsRepository,
                        DeliveryAddressRepository deliveryAddressRepository,
                        @Value("${app.delivery.charge:40}") BigDecimal deliveryCharge) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
        this.paymentSettingsRepository = paymentSettingsRepository;
        this.deliveryAddressRepository = deliveryAddressRepository;
        this.deliveryCharge = deliveryCharge;
    }

    @Transactional
    public Dtos.OrderDto checkout(String email, Dtos.CheckoutRequest req) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        Cart cart = cartRepository.findByUser_Id(u.getId()).orElseThrow(() -> new ApiException("Cart empty"));
        List<CartItem> cartItems = cartItemRepository.findByCart_Id(cart.getId());
        if (cartItems.isEmpty()) throw new ApiException("Cart is empty");

        // validate stock & compute subtotal
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem ci : cartItems) {
            Product p = ci.getProduct();
            if (!"ACTIVE".equals(p.getStatus())) throw new ApiException("Product unavailable: " + p.getName());
            if (p.getStock() < ci.getQuantity()) throw new ApiException("Insufficient stock for " + p.getName());
            BigDecimal unit = p.getDiscountPrice() != null ? p.getDiscountPrice() : p.getPrice();
            subtotal = subtotal.add(unit.multiply(BigDecimal.valueOf(ci.getQuantity())));
        }

        String method = req.getPaymentMethod() == null ? "UPI" : req.getPaymentMethod().toUpperCase();
        if (!method.equals("UPI") && !method.equals("COD")) throw new ApiException("Invalid payment method");

        String orderCode = "MSD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Order order = Order.builder()
                .orderCode(orderCode)
                .user(u)
                .subtotal(subtotal)
                .deliveryCharge(deliveryCharge)
                .totalAmount(subtotal.add(deliveryCharge))
                .paymentMethod(method)
                .paymentStatus(method.equals("COD") ? "PENDING" : "PENDING")
                .orderStatus("PENDING")
                .deliveryDate(req.getDeliveryDate())
                .deliveryTime(req.getDeliveryTime())
                .deliveryAddress(req.getDeliveryAddress())
                .latitude(req.isShareLocation() ? req.getLatitude() : null)
                .longitude(req.isShareLocation() ? req.getLongitude() : null)
                .locationShared(req.isShareLocation() && req.getLatitude() != null && req.getLongitude() != null)
                .build();
        orderRepository.save(order);

        for (CartItem ci : cartItems) {
            Product p = ci.getProduct();
            BigDecimal unit = p.getDiscountPrice() != null ? p.getDiscountPrice() : p.getPrice();
            OrderItem oi = OrderItem.builder()
                    .order(order).product(p).productName(p.getName()).imageUrl(p.getImageUrl())
                    .price(unit).quantity(ci.getQuantity()).subtotal(unit.multiply(BigDecimal.valueOf(ci.getQuantity())))
                    .build();
            orderItemRepository.save(oi);
            order.getItems().add(oi);
            // decrement stock
            p.setStock(p.getStock() - ci.getQuantity());
            productRepository.save(p);
        }

        // payment record
        Payment payment = Payment.builder()
                .order(order).method(method).amount(order.getTotalAmount()).status("PENDING").build();
        paymentRepository.save(payment);

        // delivery address record
        DeliveryAddress da = DeliveryAddress.builder()
                .user(u).order(order).label("Delivery").addressLine(req.getDeliveryAddress())
                .city(req.getCity()).state(req.getState()).pincode(req.getPincode())
                .latitude(order.getLatitude()).longitude(order.getLongitude()).build();
        deliveryAddressRepository.save(da);

        // clear cart
        cartItemRepository.deleteByCart_Id(cart.getId());

        return toDto(order, payment);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Dtos.OrderDto> myOrders(String email) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        return orderRepository.findByUser_IdOrderByCreatedAtDesc(u.getId()).stream()
                .map(o -> toDto(o, paymentRepository.findByOrder_Id(o.getId()).orElse(null))).collect(Collectors.toList());
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Dtos.OrderDto getOrder(String email, Long id, boolean admin) {
        Order o = orderRepository.findById(id).orElseThrow(() -> new ApiException("Order not found", 404));
        if (!admin) {
            User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
            if (!o.getUser().getId().equals(u.getId())) throw new ApiException("Forbidden", 403);
        }
        return toDto(o, paymentRepository.findByOrder_Id(o.getId()).orElse(null));
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Dtos.OrderDto> adminListOrders(String status) {
        List<Order> list = (status == null || status.isBlank() || status.equalsIgnoreCase("ALL"))
                ? orderRepository.findAllByOrderByCreatedAtDesc()
                : orderRepository.findByOrderStatus(status.toUpperCase());
        return list.stream().map(o -> toDto(o, paymentRepository.findByOrder_Id(o.getId()).orElse(null))).collect(Collectors.toList());
    }

    @Transactional
    public Dtos.OrderDto updateStatus(Long id, String status) {
        Order o = orderRepository.findById(id).orElseThrow(() -> new ApiException("Order not found", 404));
        o.setOrderStatus(status.toUpperCase());
        orderRepository.save(o);
        // sync payment status for COD delivered
        Payment p = paymentRepository.findByOrder_Id(id).orElse(null);
        if (p != null && "DELIVERED".equals(o.getOrderStatus()) && "COD".equals(o.getPaymentMethod())) {
            p.setStatus("PAID"); p.setVerifiedAt(java.time.LocalDateTime.now()); paymentRepository.save(p);
            o.setPaymentStatus("PAID"); orderRepository.save(o);
        }
        return toDto(o, p);
    }

    @Transactional
    public Dtos.OrderDto accept(Long id) {
        return updateStatus(id, "PROCESSING");
    }

    @Transactional
    public Dtos.OrderDto reject(Long id) {
        Order o = orderRepository.findById(id).orElseThrow(() -> new ApiException("Order not found", 404));
        o.setOrderStatus("CANCELLED");
        o.setPaymentStatus("REJECTED");
        orderRepository.save(o);
        Payment p = paymentRepository.findByOrder_Id(id).orElse(null);
        if (p != null) { p.setStatus("REJECTED"); paymentRepository.save(p); }
        // restore stock
        for (OrderItem oi : o.getItems()) {
            if (oi.getProduct() != null) {
                Product p2 = oi.getProduct();
                p2.setStock(p2.getStock() + oi.getQuantity());
                productRepository.save(p2);
            }
        }
        return toDto(o, p);
    }

    @Transactional
    public void cancelByCustomer(String email, Long id) {
        Order o = orderRepository.findById(id).orElseThrow(() -> new ApiException("Order not found", 404));
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        if (!o.getUser().getId().equals(u.getId())) throw new ApiException("Forbidden", 403);
        if (!"PENDING".equals(o.getOrderStatus())) throw new ApiException("Cannot cancel this order");
        reject(id);
    }

    @Transactional
    public Dtos.OrderDto uploadScreenshot(String email, Long orderId, String url) {
        Order o = orderRepository.findById(orderId).orElseThrow(() -> new ApiException("Order not found", 404));
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        if (!o.getUser().getId().equals(u.getId())) throw new ApiException("Forbidden", 403);
        Payment p = paymentRepository.findByOrder_Id(orderId).orElseThrow(() -> new ApiException("Payment not found"));
        p.setScreenshotUrl(url);
        p.setStatus("PENDING"); // never auto-verify
        paymentRepository.save(p);
        return toDto(o, p);
    }

    @Transactional
    public Dtos.OrderDto verifyPayment(Long paymentId, String status, String ref) {
        // find payment by id via repository? Need method. We'll fetch all? Add findById.
        Payment p = paymentRepository.findById(paymentId).orElseThrow(() -> new ApiException("Payment not found", 404));
        p.setStatus(status.toUpperCase());
        if (ref != null) p.setTransactionRef(ref);
        p.setVerifiedAt(java.time.LocalDateTime.now());
        // set verifiedBy? needs admin user; skip or set from context later
        paymentRepository.save(p);
        Order o = p.getOrder();
        if ("PAID".equals(p.getStatus())) {
            o.setPaymentStatus("PAID");
            if ("PENDING".equals(o.getOrderStatus())) o.setOrderStatus("PROCESSING");
        } else if ("REJECTED".equals(p.getStatus())) {
            o.setPaymentStatus("REJECTED");
        }
        orderRepository.save(o);
        return toDto(o, p);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Dtos.LocationDto> locations() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(o -> o.isLocationShared() && o.getLatitude() != null && o.getLongitude() != null)
                .map(o -> Dtos.LocationDto.builder()
                        .orderId(o.getId()).orderCode(o.getOrderCode())
                        .customerName(o.getUser().getFullName()).customerPhone(o.getUser().getPhone())
                        .deliveryAddress(o.getDeliveryAddress()).orderStatus(o.getOrderStatus())
                        .latitude(o.getLatitude()).longitude(o.getLongitude()).createdAt(o.getCreatedAt()).build())
                .collect(Collectors.toList());
    }

    public Dtos.OrderDto toDtoPublic(Order o) {
        return toDto(o, paymentRepository.findByOrder_Id(o.getId()).orElse(null));
    }

    private Dtos.OrderDto toDto(Order o, Payment p) {
        List<Dtos.OrderItemDto> items = o.getItems().stream().map(oi -> Dtos.OrderItemDto.builder()
                .id(oi.getId()).productId(oi.getProduct() != null ? oi.getProduct().getId() : null)
                .productName(oi.getProductName()).imageUrl(oi.getImageUrl())
                .price(oi.getPrice()).quantity(oi.getQuantity()).subtotal(oi.getSubtotal()).build())
                .collect(Collectors.toList());
        return Dtos.OrderDto.builder()
                .id(o.getId()).orderCode(o.getOrderCode()).paymentId(p != null ? p.getId() : null)
                .userId(o.getUser().getId()).customerName(o.getUser().getFullName())
                .customerEmail(o.getUser().getEmail()).customerPhone(o.getUser().getPhone())
                .subtotal(o.getSubtotal()).deliveryCharge(o.getDeliveryCharge()).totalAmount(o.getTotalAmount())
                .paymentMethod(o.getPaymentMethod()).paymentStatus(o.getPaymentStatus()).orderStatus(o.getOrderStatus())
                .deliveryDate(o.getDeliveryDate()).deliveryTime(o.getDeliveryTime()).deliveryAddress(o.getDeliveryAddress())
                .latitude(o.getLatitude()).longitude(o.getLongitude()).locationShared(o.isLocationShared())
                .items(items)
                .paymentScreenshotUrl(p != null ? p.getScreenshotUrl() : null)
                .createdAt(o.getCreatedAt()).updatedAt(o.getUpdatedAt()).build();
    }
}
