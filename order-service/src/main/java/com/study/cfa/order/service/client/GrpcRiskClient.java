package com.study.cfa.order.service.client;

import com.study.cfa.order.service.exception.FieldMappingException;
import com.study.cfa.order.service.exception.GrpcCommunicationException;
import com.study.cfa.order.service.model.CheckRiskCommand;
import com.study.cfa.order.service.model.RiskCheckResult;
import com.study.cfa.order.service.port.RiskGateway;
import com.study.cfa.risk.contract.v1.CheckOrderRequest;
import com.study.cfa.risk.contract.v1.CheckOrderResponse;
import com.study.cfa.risk.contract.v1.OrderSide;
import com.study.cfa.risk.contract.v1.RiskDecision;
import com.study.cfa.risk.contract.v1.RiskServiceGrpc;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class GrpcRiskClient implements RiskGateway {
    private final RiskServiceGrpc.RiskServiceBlockingStub stubToCallRiskService;
    @Value("${requests.deadline-of-check-risk-request-seconds}")
    private long deadlineOfCheckRiskRequest;

    @Override
    public RiskCheckResult checkRisk(CheckRiskCommand command) {
        CheckOrderRequest checkOrderRequest = buildRequest(command);

        try {
            CheckOrderResponse response = stubToCallRiskService
                    .withDeadlineAfter(deadlineOfCheckRiskRequest, TimeUnit.SECONDS)
                    .checkOrder(checkOrderRequest);

            return mapResponse(response);

        } catch (StatusRuntimeException e) {
            throw new GrpcCommunicationException(e);
        }
    }

    private RiskCheckResult mapResponse(CheckOrderResponse response) {
        return new RiskCheckResult(
                convertStrToUUID(response.getRiskCheckId()),
                pickDecision(response.getDecision()),
                response.getReason()
        );
    }

    private UUID convertStrToUUID(String riskCheckId) {
        try {
            return UUID.fromString(riskCheckId);
        } catch (RuntimeException e) {
            throw new FieldMappingException(
                    "Invalid riskCheckId returned by risk-service: %s".formatted(riskCheckId),
                    e
            );
        }
    }

    private RiskCheckResult.Decision pickDecision(RiskDecision decision) {
        return switch (decision) {
            case RiskDecision.UNRECOGNIZED, RiskDecision.RISK_DECISION_UNSPECIFIED ->
                    throw new FieldMappingException("Unknown decision: %s".formatted(decision));
            case RiskDecision.RISK_DECISION_APPROVED -> RiskCheckResult.Decision.APPROVED;
            case RiskDecision.RISK_DECISION_REJECTED -> RiskCheckResult.Decision.REJECTED;
        };
    }

    private CheckOrderRequest buildRequest(CheckRiskCommand command) {
        return CheckOrderRequest
                .newBuilder()
                .setOrderId(command.orderId().toString())
                .setClientId(command.clientId().toString())
                .setAssetCode(command.assetCode())
                .setSide(pickOrderSide(command.side()))
                .setQuantity(command.quantity().toPlainString())
                .setPrice(command.price().toPlainString())
                .build();
    }

    private OrderSide pickOrderSide(CheckRiskCommand.OrderSide sideFromCommand) {
        return switch (sideFromCommand) {
            case CheckRiskCommand.OrderSide.BUY -> OrderSide.ORDER_SIDE_BUY;
            case CheckRiskCommand.OrderSide.SELL -> OrderSide.ORDER_SIDE_SELL;
        };
    }

}
