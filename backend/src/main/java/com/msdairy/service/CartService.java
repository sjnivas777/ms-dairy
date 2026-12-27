package com.msdairy.service;

import com.msdairy.dto.Dtos;
import com.msdairy.entity.Cart;
import com.msdairy.entity.CartItem;
import com.msdairy.entity.Product;
import com.msdairy.entity.User;
import com.msdairy.repository.CartItemRepository;
import com.msdairy.repository.CartRepository;
import com.msdairy.repository.ProductRepository;
import com.msdairy.repository.UserRepository;
import com.msdairy.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final BigDecimal deliveryCharge;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository,
                       ProductRepository productRepository, UserRepository userRepository,
                       @Value("${app.delivery.charge:40}") BigDecimal deliveryCharge) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.deliveryCharge = deliveryCharge;
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUser_Id(userId).orElseGet(() -> {
            User u = userRepository.findById(userId).orElseThrow(() -> new ApiException("User not found"));
            Cart c = Cart.builder().user(u).items(new ArrayList<>()).build();
            return cartRepository.save(c);
        });
    }

    @Transactional
    public Dtos.CartDto getCart(String email) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        Cart cart = getOrCreateCart(u.getId());
        return toDto(cart);
    }

    @Transactional
    public Dtos.CartDto addItem(String email, Dtos.CartItemRequest req) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        Cart cart = getOrCreateCart(u.getId());
        Product p = productRepository.findById(req.getProductId()).orElseThrow(() -> new ApiException("Product not found", 404));
        if (!"ACTIVE".equals(p.getStatus())) throw new ApiException("Product unavailable");
        if (p.getStock() < req.getQuantity()) throw new ApiException("Insufficient stock");
        CartItem existing = cartItemRepository.findByCart_IdAndProduct_Id(cart.getId(), p.getId()).orElse(null);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + req.getQuantity());
            cartItemRepository.save(existing);
        } else {
            CartItem ci = CartItem.builder().cart(cart).product(p).quantity(req.getQuantity()).build();
            cartItemRepository.save(ci);
        }
        return getCart(email);
    }

    @Transactional
    public Dtos.CartDto updateItem(String email, Long itemId, Integer quantity) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        Cart cart = getOrCreateCart(u.getId());
        CartItem ci = cartItemRepository.findById(itemId).orElseThrow(() -> new ApiException("Item not found", 404));
        if (!ci.getCart().getId().equals(cart.getId())) throw new ApiException("Forbidden", 403);
        if (quantity <= 0) cartItemRepository.delete(ci);
        else {
            if (ci.getProduct().getStock() < quantity) throw new ApiException("Insufficient stock");
            ci.setQuantity(quantity);
            cartItemRepository.save(ci);
        }
        return getCart(email);
    }

    @Transactional
    public Dtos.CartDto removeItem(String email, Long itemId) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        Cart cart = getOrCreateCart(u.getId());
        CartItem ci = cartItemRepository.findById(itemId).orElseThrow(() -> new ApiException("Item not found", 404));
        if (!ci.getCart().getId().equals(cart.getId())) throw new ApiException("Forbidden", 403);
        cartItemRepository.delete(ci);
        return getCart(email);
    }

    @Transactional
    public Dtos.CartDto clear(String email) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        Cart cart = getOrCreateCart(u.getId());
        cartItemRepository.deleteByCart_Id(cart.getId());
        return getCart(email);
    }

    private Dtos.CartDto toDto(Cart cart) {
        List<CartItem> items = cartItemRepository.findByCart_Id(cart.getId());
        List<Dtos.CartItemDto> dtoItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem ci : items) {
            Product p = ci.getProduct();
            BigDecimal unit = p.getDiscountPrice() != null ? p.getDiscountPrice() : p.getPrice();
            BigDecimal sub = unit.multiply(BigDecimal.valueOf(ci.getQuantity()));
            subtotal = subtotal.add(sub);
            dtoItems.add(Dtos.CartItemDto.builder()
                    .id(ci.getId())
                    .productId(p.getId())
                    .productName(p.getName())
                    .imageUrl(p.getImageUrl())
                    .price(p.getPrice())
                    .discountPrice(p.getDiscountPrice())
                    .quantity(ci.getQuantity())
                    .subtotal(sub)
                    .stock(p.getStock())
                    .build());
        }
        BigDecimal delivery = dtoItems.isEmpty() ? BigDecimal.ZERO : deliveryCharge;
        BigDecimal total = subtotal.add(delivery);
        return Dtos.CartDto.builder().id(cart.getId()).items(dtoItems)
                .subtotal(subtotal).deliveryCharge(delivery).total(total).build();
    }
}
