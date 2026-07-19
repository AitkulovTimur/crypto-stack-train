create index idx_outbox_event_publication
    on outbox_event (
                     status,
                     next_attempt_at,
                     created_at
        );
