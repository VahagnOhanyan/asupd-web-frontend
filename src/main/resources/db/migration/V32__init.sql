CREATE OR REPLACE FUNCTION refresh_materialized_views_pm()
    RETURNS VOID AS
$$
BEGIN
    -- Drop existing materialized views (to handle dynamic date filters)
    DROP MATERIALIZED VIEW IF EXISTS resource_report_contract_customer_pm;
    DROP MATERIALIZED VIEW IF EXISTS resource_report_project_pm;
    DROP MATERIALIZED VIEW IF EXISTS resource_report_request_pm;
    DROP MATERIALIZED VIEW IF EXISTS resource_report_activity_pm;
    DROP MATERIALIZED VIEW IF EXISTS resource_report_activity_req_pm;
    DROP MATERIALIZED VIEW IF EXISTS collection_user_state_users_pm;
    DROP MATERIALIZED VIEW IF EXISTS collection_user_state_sum_project_pm;
    DROP MATERIALIZED VIEW IF EXISTS collection_user_state_sum_request_pm;

    -- Recreate Materialized View for Past Dates
    EXECUTE '
       CREATE MATERIALIZED VIEW resource_report_contract_customer_pm AS
SELECT row_number() over () as id,
       c.contract_number,
       cr.customer_name,
       dw.daily_work_date,
       pm.user_id
FROM public.contract c
         JOIN public.customer cr
              ON cr.customer_id = c.customer_id
         JOIN public.contract_project cp
              ON cp.contract_id = c.contract_id
         JOIN public.project p
              ON p.project_id = cp.project_id
         JOIN public.project_manager pm
              ON pm.project_id = p.project_id
         JOIN public.task t
              ON t.project_id = p.project_id
         JOIN public.stage s
              ON s.task_id = t.task_id
         JOIN public.stage_daily sd
              ON sd.stage_id = s.stage_id
         JOIN public.daily_work dw
              ON dw.daily_work_id = sd.daily_work_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
GROUP BY pm.user_id,
         c.contract_number,
         cr.customer_name,
         dw.daily_work_date
ORDER BY cr.customer_name, c.contract_number;';


    EXECUTE '
       CREATE MATERIALIZED VIEW if not exists resource_report_project_pm AS
SELECT row_number() over () as id,
       cr.customer_name,
       c.contract_number,
       p.project_name,
       p.project_id,
       dw.daily_work_date,
       pm.user_id
FROM public.contract c
         JOIN
     public.customer cr
     ON cr.customer_id = c.customer_id
         JOIN
     public.contract_project cp
     ON cp.contract_id = c.contract_id
         JOIN
     public.project p
     ON p.project_id = cp.project_id
         JOIN
     public.project_manager pm
     ON pm.project_id = p.project_id
         JOIN
     public.task t
     ON t.project_id = p.project_id
         JOIN
     public.stage s
     ON s.task_id = t.task_id
         JOIN
     public.stage_daily sd
     ON sd.stage_id = s.stage_id
         JOIN
     public.daily_work dw
     ON dw.daily_work_id = sd.daily_work_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
GROUP BY cr.customer_name,
         c.contract_number,
         p.project_name,
         p.project_id,
         dw.daily_work_date,
         pm.user_id
ORDER BY cr.customer_name,
         c.contract_number,
         p.project_name,
         p.project_id;';

    EXECUTE '
      CREATE MATERIALIZED VIEW if not exists resource_report_request_pm AS
SELECT row_number() over () as id,
       cr.customer_name,
       c.contract_number,
       r.request_number,
       r.request_id,
       CASE
           WHEN r.request_number ~ E''^\\d+$'' THEN CAST(r.request_number AS INTEGER)
           ELSE 0
           END              AS sort,
       dw.daily_work_date,
       pm.user_id
FROM public.request r
         JOIN
     public.contract c
     ON c.contract_id = r.contract_id
         JOIN
     public.contract_project cp
     ON cp.contract_id = c.contract_id
         JOIN
     public.project p
     ON p.project_id = cp.project_id
         JOIN
     public.project_manager pm
     ON pm.project_id = p.project_id
         JOIN
     public.customer cr
     ON cr.customer_id = c.customer_id
         JOIN
     public.task t
     ON t.request_id = r.request_id
         JOIN
     public.stage s
     ON s.task_id = t.task_id
         JOIN
     public.stage_daily sd
     ON sd.stage_id = s.stage_id
         JOIN
     public.daily_work dw
     ON dw.daily_work_id = sd.daily_work_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
            GROUP BY dw.daily_work_date,
         pm.user_id,
         cr.customer_name,
         c.contract_number,
         r.request_number,
         r.request_id
ORDER BY cr.customer_name,
         c.contract_number,
         sort,
         r.request_number;';

    EXECUTE '
    CREATE MATERIALIZED VIEW resource_report_activity_pm AS
    SELECT row_number() over ()    as id,
           u.user_id_number,
           p.project_id,
           SUM(dw.daily_intensity) AS total_intensity,
           dw.daily_work_date,
           pm.user_id
    FROM public.daily_work AS dw
             JOIN
         public.stage_daily AS sd ON sd.daily_work_id = dw.daily_work_id
             JOIN
         public.user AS u ON u.user_id = dw.user_id
             JOIN
         public.stage AS s ON s.stage_id = sd.stage_id
             JOIN
         public.task AS t ON t.task_id = s.task_id
             JOIN
         public.project AS p ON p.project_id = t.project_id
             JOIN
         public.project_manager AS pm ON pm.project_id = p.project_id ' ||
            ' WHERE dw.daily_work_date < CURRENT_DATE
    GROUP BY u.user_id_number,
             p.project_id,
             dw.daily_work_date,
             pm.user_id;';


    EXECUTE '
    CREATE MATERIALIZED VIEW resource_report_activity_req_pm AS
    SELECT row_number() over ()    as id,
           u.user_id_number,
           r.request_id,
           SUM(dw.daily_intensity) AS total_intensity,
           dw.daily_work_date,
           pm.user_id
    FROM public.daily_work AS dw
             JOIN
         public.stage_daily AS sd ON sd.daily_work_id = dw.daily_work_id
             JOIN
         public.user AS u ON u.user_id = dw.user_id
             JOIN
         public.stage AS s ON s.stage_id = sd.stage_id
             JOIN
         public.task AS t ON t.task_id = s.task_id
             JOIN
         public.project AS p ON p.project_id = t.project_id
             JOIN
         public.project_manager AS pm ON pm.project_id = p.project_id
             JOIN
         public.request r on r.request_id = t.request_id ' ||
            ' WHERE dw.daily_work_date < CURRENT_DATE
       GROUP BY u.user_id_number,
                r.request_id,
                dw.daily_work_date,
                pm.user_id;';


    EXECUTE '
    CREATE MATERIALIZED VIEW collection_user_state_users_pm AS
    SELECT row_number() over () as id,
           u.user_id_number,
           u.user_fullname,
           dw.daily_work_date,
           pm.user_id
    FROM public.user AS u
             JOIN
         public.daily_work AS dw ON dw.user_id = u.user_id
             JOIN
         public.stage_daily AS sd ON sd.daily_work_id = dw.daily_work_id
             JOIN
         public.stage AS s ON s.stage_id = sd.stage_id
             JOIN
         public.task AS t ON t.task_id = s.task_id
             JOIN
         public.project AS p ON p.project_id = t.project_id
             JOIN
         public.project_manager AS pm ON pm.project_id = p.project_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
    GROUP BY u.user_id_number,
             u.user_fullname,
             dw.daily_work_date,
             pm.user_id
    HAVING COUNT(u.user_id) >= 1
    ORDER BY u.user_fullname;';


    EXECUTE '
    CREATE MATERIALIZED VIEW collection_user_state_sum_project_pm AS
    SELECT row_number() over ()    as id,
           SUM(dw.daily_intensity) AS total_intensity,
           u.user_id_number,
           st.stage_type_name,
           dw.daily_work_date,
           pm.user_id
    FROM public.daily_work dw
             JOIN public.stage_daily sd ON sd.daily_work_id = dw.daily_work_id
             JOIN public.user u ON u.user_id = dw.user_id
             JOIN public.stage s ON s.stage_id = sd.stage_id
             JOIN public.task t ON t.task_id = s.task_id
             JOIN public.project p ON p.project_id = t.project_id
             JOIN public.project_manager pm ON pm.project_id = p.project_id
             JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
    group by u.user_id_number,
             st.stage_type_name,
             dw.daily_work_date,
             pm.user_id;';

    EXECUTE '
    CREATE MATERIALIZED VIEW collection_user_state_sum_request_pm AS
    SELECT row_number() over ()    as id,
           SUM(dw.daily_intensity) AS total_intensity,
           u.user_id_number,
           st.stage_type_name,
           dw.daily_work_date,
           pm.user_id
    FROM public.daily_work dw
             JOIN public.stage_daily sd ON sd.daily_work_id = dw.daily_work_id
             JOIN public.user u ON u.user_id = dw.user_id
             JOIN public.stage s ON s.stage_id = sd.stage_id
             JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id
             JOIN public.task t ON t.task_id = s.task_id
             JOIN public.project p ON p.project_id = t.project_id
             JOIN public.project_manager pm ON pm.project_id = p.project_id
             JOIN public.request r ON r.request_id = t.request_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
    group by u.user_id_number,
             st.stage_type_name,
             dw.daily_work_date,
             pm.user_id;';
    EXECUTE '

    CREATE INDEX IF NOT EXISTS idx_rrccpm_date_user ON public.resource_report_contract_customer_pm (daily_work_date, user_id);
    create unique index if not exists resource_report_contract_customer_pm_id_index on public.resource_report_contract_customer_pm (id);

    CREATE INDEX IF NOT EXISTS idx_rrppm_date_user ON public.resource_report_project_pm (daily_work_date, user_id);
    create unique index if not exists resource_report_project_pm_id_index on public.resource_report_project_pm (id);

    CREATE INDEX IF NOT EXISTS idx_rrrpm_date_user ON public.resource_report_request_pm (daily_work_date, user_id);
    create unique index if not exists resource_report_request_pm_id_index on public.resource_report_request_pm (id);

    CREATE INDEX IF NOT EXISTS idx_rapm_date_user ON public.resource_report_activity_pm (daily_work_date, user_id);
    create unique index if not exists resource_report_activity_pm_id_index on public.resource_report_activity_pm (id);

    CREATE INDEX IF NOT EXISTS idx_rareqpm_date_user ON public.resource_report_activity_req_pm (daily_work_date, user_id);
    create unique index if not exists resource_report_activity_req_pm_id_index on public.resource_report_activity_req_pm (id);

    CREATE INDEX IF NOT EXISTS idx_cuspm_date_pmuid ON public.collection_user_state_users_pm (daily_work_date, user_id);
    create unique index if not exists collection_user_state_users_pm_id_index on public.collection_user_state_users_pm (id);

    CREATE INDEX IF NOT EXISTS idx_cusspm_uid_stage_date_user ON public.collection_user_state_sum_project_pm (user_id_number, stage_type_name, daily_work_date, user_id);
    create unique index if not exists collection_user_state_sum_project_pm_id_index on public.collection_user_state_sum_project_pm (id);

    CREATE INDEX IF NOT EXISTS idx_cussrpm_uid_stage_date_user ON public.collection_user_state_sum_request_pm (user_id_number, stage_type_name, daily_work_date, user_id);
    create unique index if not exists collection_user_state_sum_request_pm_id_index on public.collection_user_state_sum_request_pm (id);';
END;
$$ LANGUAGE plpgsql;

SELECT refresh_materialized_views_pm();

CREATE VIEW resource_report_contract_customer_latest_pm AS
SELECT row_number() over () as id,
       c.contract_number,
       cr.customer_name,
       dw.daily_work_date,
       pm.user_id
FROM public.contract c
         JOIN public.customer cr
              ON cr.customer_id = c.customer_id
         JOIN public.contract_project cp
              ON cp.contract_id = c.contract_id
         JOIN public.project p
              ON p.project_id = cp.project_id
         JOIN public.project_manager pm
              ON pm.project_id = p.project_id
         JOIN public.task t
              ON t.project_id = p.project_id
         JOIN public.stage s
              ON s.task_id = t.task_id
         JOIN public.stage_daily sd
              ON sd.stage_id = s.stage_id
         JOIN public.daily_work dw
              ON dw.daily_work_id = sd.daily_work_id
GROUP BY pm.user_id,
         c.contract_number,
         cr.customer_name,
         dw.daily_work_date
ORDER BY cr.customer_name, c.contract_number;

CREATE VIEW resource_report_project_latest_pm AS
SELECT row_number() over () as id,
       cr.customer_name,
       c.contract_number,
       p.project_name,
       p.project_id,
       dw.daily_work_date,
       pm.user_id
FROM public.contract c
         JOIN
     public.customer cr
     ON cr.customer_id = c.customer_id
         JOIN
     public.contract_project cp
     ON cp.contract_id = c.contract_id
         JOIN
     public.project p
     ON p.project_id = cp.project_id
         JOIN
     public.project_manager pm
     ON pm.project_id = p.project_id
         JOIN
     public.task t
     ON t.project_id = p.project_id
         JOIN
     public.stage s
     ON s.task_id = t.task_id
         JOIN
     public.stage_daily sd
     ON sd.stage_id = s.stage_id
         JOIN
     public.daily_work dw
     ON dw.daily_work_id = sd.daily_work_id
GROUP BY cr.customer_name,
         c.contract_number,
         p.project_name,
         p.project_id,
         dw.daily_work_date,
         pm.user_id
ORDER BY cr.customer_name,
         c.contract_number,
         p.project_name,
         p.project_id;

CREATE VIEW resource_report_request_latest_pm AS
SELECT row_number() over () as id,
       cr.customer_name,
       c.contract_number,
       r.request_number,
       r.request_id,
       CASE
           WHEN r.request_number ~ E'^\\d+$' THEN CAST(r.request_number AS INTEGER)
           ELSE 0
           END              AS sort,
       dw.daily_work_date,
       pm.user_id
FROM public.request r
         JOIN
     public.contract c
     ON c.contract_id = r.contract_id
         JOIN
     public.contract_project cp
     ON cp.contract_id = c.contract_id
         JOIN
     public.project p
     ON p.project_id = cp.project_id
         JOIN
     public.project_manager pm
     ON pm.project_id = p.project_id
         JOIN
     public.customer cr
     ON cr.customer_id = c.customer_id
         JOIN
     public.task t
     ON t.request_id = r.request_id
         JOIN
     public.stage s
     ON s.task_id = t.task_id
         JOIN
     public.stage_daily sd
     ON sd.stage_id = s.stage_id
         JOIN
     public.daily_work dw
     ON dw.daily_work_id = sd.daily_work_id
GROUP BY dw.daily_work_date,
         pm.user_id,
         cr.customer_name,
         c.contract_number,
         r.request_number,
         r.request_id
ORDER BY cr.customer_name,
         c.contract_number,
         sort,
         r.request_number;


CREATE VIEW resource_report_activity_latest_pm AS
SELECT row_number() over ()    as id,
       u.user_id_number,
       p.project_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       pm.user_id
FROM public.daily_work AS dw
         JOIN
     public.stage_daily AS sd ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.user AS u ON u.user_id = dw.user_id
         JOIN
     public.stage AS s ON s.stage_id = sd.stage_id
         JOIN
     public.task AS t ON t.task_id = s.task_id
         JOIN
     public.project AS p ON p.project_id = t.project_id
         JOIN
     public.project_manager AS pm ON pm.project_id = p.project_id
GROUP BY u.user_id_number,
         p.project_id,
         dw.daily_work_date,
         pm.user_id;

CREATE VIEW resource_report_activity_req_latest_pm AS
SELECT row_number() over ()    as id,
       u.user_id_number,
       r.request_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       pm.user_id
FROM public.daily_work AS dw
         JOIN
     public.stage_daily AS sd ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.user AS u ON u.user_id = dw.user_id
         JOIN
     public.stage AS s ON s.stage_id = sd.stage_id
         JOIN
     public.task AS t ON t.task_id = s.task_id
         JOIN
     public.project AS p ON p.project_id = t.project_id
         JOIN
     public.project_manager AS pm ON pm.project_id = p.project_id
         JOIN
     public.request r on r.request_id = t.request_id
GROUP BY u.user_id_number,
         r.request_id,
         dw.daily_work_date,
         pm.user_id;


CREATE VIEW collection_user_state_users_latest_pm AS
SELECT row_number() over () as id,
       u.user_id_number,
       u.user_fullname,
       dw.daily_work_date,
       pm.user_id
FROM public.user AS u
         JOIN
     public.daily_work AS dw ON dw.user_id = u.user_id
         JOIN
     public.stage_daily AS sd ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.stage AS s ON s.stage_id = sd.stage_id
         JOIN
     public.task AS t ON t.task_id = s.task_id
         JOIN
     public.project AS p ON p.project_id = t.project_id
         JOIN
     public.project_manager AS pm ON pm.project_id = p.project_id
GROUP BY u.user_id_number,
         u.user_fullname,
         dw.daily_work_date,
         pm.user_id
HAVING COUNT(u.user_id) >= 1
ORDER BY u.user_fullname;

CREATE VIEW collection_user_state_sum_project_latest_pm AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       u.user_id_number,
       st.stage_type_name,
       dw.daily_work_date,
       pm.user_id
FROM public.daily_work dw
         JOIN public.stage_daily sd ON sd.daily_work_id = dw.daily_work_id
         JOIN public.user u ON u.user_id = dw.user_id
         JOIN public.stage s ON s.stage_id = sd.stage_id
         JOIN public.task t ON t.task_id = s.task_id
         JOIN public.project p ON p.project_id = t.project_id
         JOIN public.project_manager pm ON pm.project_id = p.project_id
         JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id
group by u.user_id_number,
         st.stage_type_name,
         dw.daily_work_date,
         pm.user_id;

CREATE VIEW collection_user_state_sum_request_latest_pm AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       u.user_id_number,
       st.stage_type_name,
       dw.daily_work_date,
       pm.user_id
FROM public.daily_work dw
         JOIN public.stage_daily sd ON sd.daily_work_id = dw.daily_work_id
         JOIN public.user u ON u.user_id = dw.user_id
         JOIN public.stage s ON s.stage_id = sd.stage_id
         JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id
         JOIN public.task t ON t.task_id = s.task_id
         JOIN public.project p ON p.project_id = t.project_id
         JOIN public.project_manager pm ON pm.project_id = p.project_id
         JOIN public.request r ON r.request_id = t.request_id
group by u.user_id_number,
         st.stage_type_name,
         dw.daily_work_date,
         pm.user_id;











