package com.study.cfa.risk.service.grpc;

import com.study.cfa.risk.contract.v1.CheckOrderRequest;
import com.study.cfa.risk.contract.v1.CheckOrderResponse;
import com.study.cfa.risk.contract.v1.OrderSide;
import com.study.cfa.risk.contract.v1.RiskDecision;
import com.study.cfa.risk.contract.v1.RiskServiceGrpc;
import com.study.cfa.risk.service.dto.RiskRequestInvalidResult;
import com.study.cfa.risk.service.dto.RiskRequestValidResult;
import com.study.cfa.risk.service.dto.RiskRequestValidateResultParent;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RiskGrpcService extends RiskServiceGrpc.RiskServiceImplBase {
    private static final String TEXT_OF_RISK_DECISION_REJECTED = "Order amount exceeds maximum allowed";
    @Value("${risk-properties.max-order-amount}")
    private BigDecimal maxOrderAmount;

    @Override
    public void checkOrder(
            CheckOrderRequest request,
            StreamObserver<CheckOrderResponse> responseObserver
    ) {
        RiskRequestValidateResultParent result = validateCheckRiskRequest(request);

        switch (result) {
            case RiskRequestValidResult validResult -> {
                BigDecimal quantity = validResult.getQuantity();
                BigDecimal price = validResult.getPrice();

                CheckOrderResponse.Builder responseBuilder =
                        CheckOrderResponse.newBuilder()
                                .setRiskCheckId(UUID.randomUUID().toString());
                if (quantity.multiply(price).compareTo(maxOrderAmount) <= 0) {
                    responseBuilder
                            .setDecision(RiskDecision.RISK_DECISION_APPROVED);
                } else {
                    responseBuilder
                            .setDecision(RiskDecision.RISK_DECISION_REJECTED)
                            .setReason(TEXT_OF_RISK_DECISION_REJECTED);
                }
                responseObserver.onNext(responseBuilder.build());
                responseObserver.onCompleted();

            }

            case RiskRequestInvalidResult invalidResult -> responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(invalidResult.message())
                            .asRuntimeException()

            );
        }
    }

    private RiskRequestValidateResultParent validateCheckRiskRequest(CheckOrderRequest request) {
        if (request == null) {
            return new RiskRequestInvalidResult(List.of("Check risk request is null"));
        }

        List<String> errorList = new ArrayList<>();
        RiskRequestValidResult riskRequestValidResult = new RiskRequestValidResult();

        convertStrToUUID(request.getOrderId())
                .ifPresentOrElse(
                        riskRequestValidResult::setOrderId,
                        () -> errorList.add("Invalid order id: " + request.getOrderId())
                );

        convertStrToUUID(request.getClientId())
                .ifPresentOrElse(
                        riskRequestValidResult::setClientId,
                        () -> errorList.add("Invalid client id: " + request.getClientId())
                );

        String assetCode = request.getAssetCode();
        if (assetCode.isBlank()) {
            errorList.add("Asset code must not be blank");
        } else {
            riskRequestValidResult.setAssetCode(assetCode);
        }

        OrderSide side = request.getSide();
        if (side == OrderSide.ORDER_SIDE_UNSPECIFIED ||
                side == OrderSide.UNRECOGNIZED)
            errorList.add("Unspecified order side");
        else
            riskRequestValidResult.setSide(side);


        processStrToBigDecimal(request.getQuantity(), errorList, "Quantity")
                .ifPresent(riskRequestValidResult::setQuantity);

        processStrToBigDecimal(request.getPrice(), errorList, "Price")
                .ifPresent(riskRequestValidResult::setPrice);

        return errorList.isEmpty()
                ? riskRequestValidResult
                : new RiskRequestInvalidResult(errorList);

    }

    private Optional<UUID> convertStrToUUID(String strToConvert) {
        try {
            UUID orderIdParsed = UUID.fromString(strToConvert);
            return Optional.of(orderIdParsed);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private Optional<BigDecimal> processStrToBigDecimal(String strToConvert, List<String> errorList, String field) {
        try {
            BigDecimal parsedValue = new BigDecimal(strToConvert);

            if (parsedValue.compareTo(BigDecimal.ZERO) <= 0) {
                errorList.add("%s must be positive: %s".formatted(field, parsedValue));
                return Optional.empty();
            } else
                return Optional.of(parsedValue);
        } catch (NumberFormatException exception) {
            errorList.add("Invalid %s that can't be parsed: %s".formatted(field.toLowerCase(), strToConvert));
            return Optional.empty();
        }
    }

}
