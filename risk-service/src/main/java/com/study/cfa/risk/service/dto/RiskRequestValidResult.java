package com.study.cfa.risk.service.dto;

import com.study.cfa.risk.contract.v1.OrderSide;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public final class RiskRequestValidResult extends RiskRequestValidateResultParent {
    private UUID orderId;
    private UUID clientId;
    private String assetCode;
    private OrderSide side;
    private BigDecimal quantity;
    private BigDecimal price;
}
