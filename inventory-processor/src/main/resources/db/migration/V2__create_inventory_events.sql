CREATE TABLE inventory_events (
    id           BIGSERIAL    PRIMARY KEY,
    sku          VARCHAR(50)  NOT NULL,
    event_type   VARCHAR(20)  NOT NULL,
    quantity     INTEGER      NOT NULL,
    occurred_at  TIMESTAMPTZ  NOT NULL,
    source       VARCHAR(100) NOT NULL,
    notes        VARCHAR(500),

    CONSTRAINT fk_sku FOREIGN KEY (sku) REFERENCES inventory_items(sku)
);

CREATE INDEX idx_events_sku         ON inventory_events(sku);
CREATE INDEX idx_events_occurred_at ON inventory_events(occurred_at DESC);