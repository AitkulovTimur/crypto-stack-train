package com.study.cfa.order.service.exception;

public class FieldMappingException extends RuntimeException {
    public FieldMappingException(String message, Exception cause) {
        super(message, cause);
    }

    public FieldMappingException(String message) {
        super(message);
    }
}
