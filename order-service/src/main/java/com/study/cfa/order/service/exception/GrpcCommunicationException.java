package com.study.cfa.order.service.exception;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.Getter;

@Getter
public class GrpcCommunicationException extends RuntimeException {
    private final Status.Code statusCode;
    private final String description;

    public GrpcCommunicationException(StatusRuntimeException exception) {
        super(
                "Risk service call failed: %s — %s".formatted(
                        exception.getStatus().getCode(),
                        exception.getStatus().getDescription()
                ),
                exception
        );

        this.statusCode = exception.getStatus().getCode();
        this.description = exception.getStatus().getDescription();
    }
}
