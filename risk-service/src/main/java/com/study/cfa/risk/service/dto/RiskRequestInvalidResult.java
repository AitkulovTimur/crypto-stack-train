package com.study.cfa.risk.service.dto;

import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public final class RiskRequestInvalidResult extends RiskRequestValidateResultParent {
    private final List<String> errors;

    public String message() {
        return "There are validation errors: " + String.join("; ", errors);
    }

}
