package com.study.cfa.order.service.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record CheckRiskCommand(
        @NotNull(message = "The id of order is required")
        UUID orderId,
        @NotNull(message = "The client id is required")
        UUID clientId,
        @NotBlank(message = "You must specify asset code")
        String assetCode,
        @NotNull(message = "The side of order is required")
        OrderSide side,
        @NotNull(message = "The quantity of order is required")
        @Positive
        BigDecimal quantity,
        @NotNull(message = "The price of order is required")
        @Positive
        BigDecimal price
) {
    public enum OrderSide {
        BUY,
        SELL
    }
}
