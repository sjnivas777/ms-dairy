package com.msdairy.controller;

import com.msdairy.dto.Dtos;
import com.msdairy.service.PaymentSettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PaymentSettingsController {
    private final PaymentSettingsService paymentSettingsService;
    public PaymentSettingsController(PaymentSettingsService s) { this.paymentSettingsService = s; }

    @GetMapping("/payment-settings/public")
    public ResponseEntity<Dtos.PaymentSettingsDto> publicSettings() { return ResponseEntity.ok(paymentSettingsService.get()); }
}
