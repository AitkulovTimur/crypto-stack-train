create table orders
(
    id              uuid primary key,
    idempotency_key varchar(128)    not null,
    request_hash    varchar(64)     not null,

    client_id       uuid            not null,
    asset_code      varchar(64)     not null,
    side            varchar(16)     not null,

-- Numeric precision is selected for high-precision financial values.
-- The scale of 18 also supports assets represented with up to
-- 18 decimal places, which is common for blockchain tokens.
--     В общем 38 цифр максимум, но после запятой — 18
    quantity        numeric(38, 18) not null,
    price           numeric(38, 18) not null,

    status          varchar(32)     not null,
    risk_check_id   uuid            not null,
    risk_reason     text,

    version         bigint          not null default 0,
    created_at      timestamptz     not null,
    updated_at      timestamptz     not null,

    constraint uk_orders_idempotency_key
        unique (idempotency_key),

    constraint chk_orders_request_hash_length
        check (length(request_hash) = 64),

    constraint chk_orders_side
        check (side in (
                        'BUY',
                        'SELL'
            )),

    constraint chk_orders_status
        check (status in (
                          'RISK_APPROVED',
                          'RISK_REJECTED'
            )),

    constraint chk_orders_quantity_positive
        check (quantity > 0),

    constraint chk_orders_price_positive
        check (price > 0)
);