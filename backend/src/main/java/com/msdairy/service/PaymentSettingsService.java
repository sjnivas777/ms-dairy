package com.msdairy.service;

import com.msdairy.dto.Dtos;
import com.msdairy.entity.PaymentSettings;
import com.msdairy.repository.PaymentSettingsRepository;
import com.msdairy.exception.ApiException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PaymentSettingsService {
    private final PaymentSettingsRepository repository;

    public PaymentSettingsService(PaymentSettingsRepository repository) {
        this.repository = repository;
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Dtos.PaymentSettingsDto get() {
        PaymentSettings ps = repository.findTopByOrderByIdAsc().orElseGet(() -> {
            PaymentSettings n = new PaymentSettings();
            n.setCodEnabled(true);
            return repository.save(n);
        });
        return toDto(ps);
    }

    public Dtos.PaymentSettingsDto update(Dtos.PaymentSettingsDto req) {
        PaymentSettings ps = repository.findTopByOrderByIdAsc().orElseGet(() -> new PaymentSettings());
        if (req.getUpiId() != null) ps.setUpiId(req.getUpiId());
        if (req.getQrImageUrl() != null) ps.setQrImageUrl(req.getQrImageUrl());
        if (req.getInstructions() != null) ps.setInstructions(req.getInstructions());
        ps.setCodEnabled(req.isCodEnabled());
        repository.save(ps);
        return toDto(ps);
    }

    public Dtos.PaymentSettingsDto updateQr(String url, String upiId, String instructions, Boolean cod) {
        PaymentSettings ps = repository.findTopByOrderByIdAsc().orElseGet(() -> new PaymentSettings());
        if (url != null) ps.setQrImageUrl(url);
        if (upiId != null) ps.setUpiId(upiId);
        if (instructions != null) ps.setInstructions(instructions);
        if (cod != null) ps.setCodEnabled(cod);
        repository.save(ps);
        return toDto(ps);
    }

    private Dtos.PaymentSettingsDto toDto(PaymentSettings ps) {
        return Dtos.PaymentSettingsDto.builder()
                .id(ps.getId()).upiId(ps.getUpiId()).qrImageUrl(ps.getQrImageUrl())
                .instructions(ps.getInstructions()).codEnabled(ps.isCodEnabled()).build();
    }
}
