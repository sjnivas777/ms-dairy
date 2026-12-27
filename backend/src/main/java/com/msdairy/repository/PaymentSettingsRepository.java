package com.msdairy.repository;

import com.msdairy.entity.PaymentSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PaymentSettingsRepository extends JpaRepository<PaymentSettings, Long> {
    Optional<PaymentSettings> findTopByOrderByIdAsc();
}
