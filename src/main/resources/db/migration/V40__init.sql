CREATE TABLE materialized_view_update
(
    id                 SERIAL PRIMARY KEY,
    materialized_views TEXT        NOT NULL,
    update_date        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO materialized_view_update (materialized_views)
VALUES ('refresh_materialized_views'),
       ('refresh_materialized_views_super'),
       ('refresh_materialized_views_common'),
       ('refresh_materialized_views_pm'),
       ('refresh_materialized_views_ls'),
       ('refresh_materialized_views_user');





