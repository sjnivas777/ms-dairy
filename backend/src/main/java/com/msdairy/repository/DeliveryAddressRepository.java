package com.msdairy.repository;

import com.msdairy.entity.DeliveryAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DeliveryAddressRepository extends JpaRepository<DeliveryAddress, Long> {
    List<DeliveryAddress> findByUser_Id(Long userId);
    Optional<DeliveryAddress> findByOrder_Id(Long orderId);
}
