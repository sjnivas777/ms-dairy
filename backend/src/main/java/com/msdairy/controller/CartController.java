package com.msdairy.controller;

import com.msdairy.dto.Dtos;
import com.msdairy.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;
    public CartController(CartService cartService) { this.cartService = cartService; }

    @GetMapping
    public ResponseEntity<Dtos.CartDto> get(Authentication auth) { return ResponseEntity.ok(cartService.getCart(auth.getName())); }

    @PostMapping("/items")
    public ResponseEntity<Dtos.CartDto> add(Authentication auth, @RequestBody Dtos.CartItemRequest req) {
        return ResponseEntity.ok(cartService.addItem(auth.getName(), req));
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<Dtos.CartDto> update(Authentication auth, @PathVariable Long id, @RequestBody Map<String,Integer> body) {
        return ResponseEntity.ok(cartService.updateItem(auth.getName(), id, body.get("quantity")));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Dtos.CartDto> remove(Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(cartService.removeItem(auth.getName(), id));
    }

    @DeleteMapping
    public ResponseEntity<Dtos.CartDto> clear(Authentication auth) { return ResponseEntity.ok(cartService.clear(auth.getName())); }
}
