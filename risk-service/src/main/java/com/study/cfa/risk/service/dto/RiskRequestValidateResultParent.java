package com.study.cfa.risk.service.dto;

public abstract sealed class RiskRequestValidateResultParent
        permits RiskRequestInvalidResult, RiskRequestValidResult {

}
