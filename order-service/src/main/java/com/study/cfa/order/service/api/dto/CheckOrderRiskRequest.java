package com.study.cfa.order.service.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record CheckOrderRiskRequest(
        @NotNull
        UUID orderId,

        @NotNull
        UUID clientId,

        @NotBlank
        String assetCode,

        @NotNull
        Side side,

        @NotNull
        @Positive
        BigDecimal quantity,

        @NotNull
        @Positive
        BigDecimal price
) {
    public enum Side {
        BUY,
        SELL
    }
}