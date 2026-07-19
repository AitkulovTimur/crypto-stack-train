package com.study.cfa.order.service.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "orders",
        //такой подход гибче, чем над полем. Позволяет накинуть констреинт
        // даже на несколько полей
        //columnNames = {"user_id", "external_id"} — уникальна именно их связка
        //НО самое главное - можно дать нормальное имя
        //если будет ошибка, можно будет понять просто по имени
        //какой именно ограничение нарушено
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_orders_idempotency_key",
                        columnNames = "idempotency_key"
                )
        }
)
public class OrderEntity {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(
            name = ("idempotency_key"),
            nullable = false,
            length = 128
    )
    private String idempotencyKey;

    @Column(
            name = "request_hash",
            nullable = false,
            length = 64
    )
    private String requestHash;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(
            name = "asset_code",
            nullable = false,
            length = 64
    )
    private String assetCode;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "side",
            nullable = false,
            length = 16
    )
    private OrderEntitySide side;
    @Column(
            name = "quantity",
            nullable = false,
            precision = 38,
            scale = 18
    )
    private BigDecimal quantity;

    @Column(
            name = "price",
            nullable = false,
            precision = 38,
            scale = 18
    )
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 32
    )
    private OrderStatus status;

    @Column(name = "risk_check_id", nullable = false)
    private UUID riskCheckId;

    @Column(name = "risk_reason")
    private String riskReason;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
