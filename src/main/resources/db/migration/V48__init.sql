CREATE TABLE materialized_view_update
(
    id                     SERIAL PRIMARY KEY,
    materialized_view_name TEXT        NOT NULL,
    update_date            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);