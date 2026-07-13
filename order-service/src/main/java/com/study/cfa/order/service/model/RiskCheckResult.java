package com.study.cfa.order.service.model;

import java.util.UUID;

public record RiskCheckResult(
        UUID riskCheckId,
        Decision decision,
        String reason
) {
    public enum Decision {
        APPROVED,
        REJECTED
    }
}
