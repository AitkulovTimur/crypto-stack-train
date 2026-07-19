create table outbox_event
(
    id              uuid primary key,
    aggregate_id    uuid         not null,
    aggregate_type  varchar(64)  not null,
    event_type      varchar(64)  not null,

    topic           varchar(128) not null,
    event_key       varchar(128) not null,
    payload         jsonb        not null,

    status          varchar(32)  not null,
    attempts        integer      not null default 0 check (attempts >= 0),
    next_attempt_at timestamptz  not null,
    last_error      text,
--   в случае, если обработка падает, а publisher выставляет PROCESSING
    locked_at       timestamptz,
    locked_by       varchar(128),

    created_at      timestamptz  not null,
    published_at    timestamptz,


    constraint chk_outbox_status
        check (status in (
                          'NEW',
                          'PROCESSING',
                          'PUBLISHED',
                          'FAILED'
            ))
);
