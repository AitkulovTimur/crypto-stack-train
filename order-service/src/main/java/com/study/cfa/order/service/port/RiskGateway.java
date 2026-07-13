package com.study.cfa.order.service.port;

import com.study.cfa.order.service.model.CheckRiskCommand;
import com.study.cfa.order.service.model.RiskCheckResult;


public interface RiskGateway {

    RiskCheckResult checkRisk(CheckRiskCommand command);
}