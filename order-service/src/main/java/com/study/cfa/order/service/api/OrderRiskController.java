package com.study.cfa.order.service.api;

import com.study.cfa.order.service.api.dto.CheckOrderRiskRequest;
import com.study.cfa.order.service.api.dto.CheckOrderRiskResponse;
import com.study.cfa.order.service.application.OrderAppService;
import com.study.cfa.order.service.model.CheckRiskCommand;
import com.study.cfa.order.service.model.RiskCheckResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/v1/risk-checks")
public class OrderRiskController {
    private final OrderAppService orderAppService;

    @PostMapping
    public ResponseEntity<CheckOrderRiskResponse> checkRisk(
            @Valid @RequestBody CheckOrderRiskRequest request) {
        CheckRiskCommand command = convertRequestToCommand(request);

        RiskCheckResult result = orderAppService.checkRisk(command);

        return ResponseEntity.ok(convertResultToResponse(result));

    }

    private CheckOrderRiskResponse convertResultToResponse(RiskCheckResult riskCheckResult) {
        return new CheckOrderRiskResponse(
                riskCheckResult.riskCheckId(),
                pickDecision(riskCheckResult.decision()),
                riskCheckResult.reason()
        );
    }

    private CheckOrderRiskResponse.Decision pickDecision(RiskCheckResult.Decision decision) {
        return switch (decision) {
            case RiskCheckResult.Decision.APPROVED -> CheckOrderRiskResponse.Decision.APPROVED;
            case RiskCheckResult.Decision.REJECTED -> CheckOrderRiskResponse.Decision.REJECTED;
        };
    }

    private CheckRiskCommand convertRequestToCommand(CheckOrderRiskRequest request) {
        return CheckRiskCommand
                .builder()
                .orderId(request.orderId())
                .clientId(request.clientId())
                .assetCode(request.assetCode())
                .side(pickOrderSide(request.side()))
                .quantity(request.quantity())
                .price(request.price())
                .build();
    }

    private CheckRiskCommand.OrderSide pickOrderSide(CheckOrderRiskRequest.Side side) {
        return switch (side) {
            case BUY -> CheckRiskCommand.OrderSide.BUY;
            case SELL -> CheckRiskCommand.OrderSide.SELL;
        };
    }
}
