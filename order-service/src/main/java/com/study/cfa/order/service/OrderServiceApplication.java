package com.study.cfa.order.service;

import com.study.cfa.risk.contract.v1.RiskServiceGrpc;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.grpc.client.ImportGrpcClients;

@SpringBootApplication
@ImportGrpcClients(
        //логический канал
        target = "risk-service",
        types = RiskServiceGrpc.RiskServiceBlockingStub.class
)
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}