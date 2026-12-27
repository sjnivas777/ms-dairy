package com.msdairy.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_settings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "upi_id", length = 120)
    private String upiId;

    @Column(name = "qr_image_url", length = 500)
    private String qrImageUrl;

    @Column(name = "instructions", columnDefinition = "TEXT")
    private String instructions;

    @Column(name = "cod_enabled", nullable = false)
    private boolean codEnabled = true;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
