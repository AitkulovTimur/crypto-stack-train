package com.study.cfa.order.service.api.error;

import com.study.cfa.order.service.exception.FieldMappingException;
import com.study.cfa.order.service.exception.GrpcCommunicationException;
import io.grpc.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GeneralExceptionHandler {

    @ExceptionHandler(GrpcCommunicationException.class)
    public ProblemDetail handleGrpcCommunicationException(GrpcCommunicationException e) {
        log.error("Risk service communication error", e);
        HttpStatus converterHttpStatus = mapGrpcStatusToHttpStatus(e.getStatusCode());

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                converterHttpStatus,
                buildGrpcErrorDetail(e)
        );

        problemDetail.setTitle("Risk service communication error");
        problemDetail.setProperty(
                "grpcStatus",
                e.getStatusCode().name()
        );

        return problemDetail;
    }

    @ExceptionHandler(FieldMappingException.class)
    public ProblemDetail handleFieldMappingException(FieldMappingException fieldMappingException) {
        log.error("Invalid response from risk service", fieldMappingException);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_GATEWAY,
                fieldMappingException.getMessage()
        );

        problemDetail.setTitle("Invalid response from risk service");
        return problemDetail;
    }

    private String buildGrpcErrorDetail(GrpcCommunicationException e) {
        if (e.getDescription() == null || e.getDescription().isBlank()) {
            return "Some error appeared while calling risk service";
        }

        return e.getDescription();
    }

    private HttpStatus mapGrpcStatusToHttpStatus(Status.Code statusCode) {
        return switch (statusCode) {
            case DEADLINE_EXCEEDED -> HttpStatus.GATEWAY_TIMEOUT;
            case UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            default -> HttpStatus.BAD_GATEWAY;
        };
    }
}
