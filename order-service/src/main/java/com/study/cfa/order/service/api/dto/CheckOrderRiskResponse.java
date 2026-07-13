package com.study.cfa.order.service.api.dto;

import java.util.UUID;

public record CheckOrderRiskResponse(
        UUID riskCheckId,
        Decision decision,
        String reason
) {
    public enum Decision {
        APPROVED,
        REJECTED
    }
}