package com.msdairy.repository;

import com.msdairy.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCart_IdAndProduct_Id(Long cartId, Long productId);
    void deleteByCart_Id(Long cartId);
    List<CartItem> findByCart_Id(Long cartId);
}
