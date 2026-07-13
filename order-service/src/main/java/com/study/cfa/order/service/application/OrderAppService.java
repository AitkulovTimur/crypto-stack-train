package com.study.cfa.order.service.application;

import com.study.cfa.order.service.model.CheckRiskCommand;
import com.study.cfa.order.service.model.RiskCheckResult;
import com.study.cfa.order.service.port.RiskGateway;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@RequiredArgsConstructor
@Validated
public class OrderAppService {
    private final RiskGateway riskGateway;

    public RiskCheckResult checkRisk(@Valid CheckRiskCommand command) {
        return riskGateway.checkRisk(command);
    }


}
