CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE resources (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT resources_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT resources_name_unique UNIQUE (name)
);

CREATE TABLE reservations (
    id UUID PRIMARY KEY,
    resource_id UUID NOT NULL REFERENCES resources(id),
    customer_name VARCHAR(160) NOT NULL,
    customer_email VARCHAR(254) NOT NULL,
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(24) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT reservations_customer_name_not_blank CHECK (length(trim(customer_name)) > 0),
    CONSTRAINT reservations_customer_email_not_blank CHECK (length(trim(customer_email)) > 0),
    CONSTRAINT reservations_time_order CHECK (ends_at > starts_at),
    CONSTRAINT reservations_status_allowed CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED'))
);

CREATE INDEX reservations_resource_starts_at_idx
    ON reservations (resource_id, starts_at);

CREATE INDEX reservations_status_starts_at_idx
    ON reservations (status, starts_at);

ALTER TABLE reservations
    ADD CONSTRAINT reservations_no_confirmed_overlap
    EXCLUDE USING gist (
        resource_id WITH =,
        tstzrange(starts_at, ends_at, '[)') WITH &&
    )
    WHERE (status = 'CONFIRMED');
