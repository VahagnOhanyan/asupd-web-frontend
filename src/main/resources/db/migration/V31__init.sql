CREATE OR REPLACE FUNCTION refresh_materialized_views_common()
    RETURNS VOID AS
$$
BEGIN
    -- Drop existing materialized views (to handle dynamic date filters)
    DROP MATERIALIZED VIEW IF EXISTS sum_by_user_task_stage_period;
    DROP MATERIALIZED VIEW IF EXISTS task_intensity;
    DROP MATERIALIZED VIEW IF EXISTS non_project_intensity;
    DROP MATERIALIZED VIEW IF EXISTS collection_work_book_user_tasks;
    DROP MATERIALIZED VIEW IF EXISTS collection_user_state_sum_intensity_super;

    -- Recreate Materialized View for Past Dates
    EXECUTE '
     CREATE MATERIALIZED VIEW sum_by_user_task_stage_period AS
SELECT row_number() over () as id,
       sum(daily_intensity),
       task_number,
       stage_type_name,
       user_fullname,
       daily_work_date
FROM public.daily_work dw
         join public.user u on u.user_id = dw.user_id
         join public.stage_daily sd on sd.daily_work_id = dw.daily_work_id
         join public.stage s on s.stage_id = sd.stage_id
         join public.stage_type st on st.stage_type_id = s.stage_type_id
         join public.task t on t.task_id = s.task_id
group by task_number, stage_type_name, user_fullname, daily_work_date;';


    EXECUTE '
CREATE MATERIALIZED VIEW task_intensity AS
SELECT row_number() OVER ()    AS id,
       t.task_id,
       st.stage_type_name,
       sum(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date
FROM daily_work dw
         JOIN stage_daily sd ON dw.daily_work_id = sd.daily_work_id
         JOIN stage s ON sd.stage_id = s.stage_id
         JOIN public.stage_type st on st.stage_type_id = s.stage_type_id
         JOIN task t ON s.task_id = t.task_id
GROUP BY t.task_id,st.stage_type_name, dw.daily_work_date
ORDER BY t.task_id;';


    EXECUTE '
CREATE MATERIALIZED VIEW non_project_intensity AS
SELECT row_number() over () as id,
       sum(daily_intensity),
       u.user_id_number,
       ust.user_stage_type_name,
       dw.daily_work_date
FROM public.daily_work dw
         JOIN public.user_stage_daily usd
              ON usd.daily_work_id = dw.daily_work_id
         JOIN public.user_stage us
              ON us.user_stage_id = usd.user_stage_id
         JOIN public.user_stage_type ust
              ON ust.user_stage_type_id = us.user_stage_type_id
         JOIN public.user u
              ON u.user_id = us.user_id
            GROUP BY
    u.user_id_number,
    ust.user_stage_type_name,
    dw.daily_work_date;';


    EXECUTE '
CREATE MATERIALIZED VIEW collection_work_book_user_tasks AS
SELECT row_number() over () as id,
       u.user_id_number,
       u.user_fullname,
       cr.customer_name,
       r.request_number,
       t.task_number,
       t.task_pa_intensity,
       t.task_tz_intensity,
       tu.task_uom_name,
       t.task_unit_plan,
       t.task_unit_fact,
       ss.status_name,
       t.task_out,
       p.project_name,
       ct.contract_number,
       dw.daily_work_date,
       u.user_id,
       us.user_id           as us_user_id
FROM public.task t
         JOIN public.stage s ON s.task_id = t.task_id
         LEFT JOIN public.task_uom tu ON tu.task_uom_id = t.task_uom_id
         JOIN public.project p ON p.project_id = t.project_id
         JOIN public.contract_project cp ON cp.project_id = p.project_id
         JOIN public.contract ct ON ct.contract_id = cp.contract_id
         JOIN public.status ss ON ss.status_id = t.status_id
         JOIN public.stage_daily sd ON sd.stage_id = s.stage_id
         JOIN public.daily_work dw ON dw.daily_work_id = sd.daily_work_id
         JOIN public.user u ON u.user_id = dw.user_id
         LEFT JOIN public.user_subordination us ON us.user_sub_id = u.user_id
         LEFT JOIN public.request r ON r.request_id = t.request_id
         JOIN public.customer cr ON cr.customer_id = ct.customer_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
GROUP BY u.user_id_number,
         u.user_fullname,
         cr.customer_name,
         r.request_number,
         t.task_number,
         t.task_pa_intensity,
         t.task_tz_intensity,
         tu.task_uom_name,
         t.task_unit_plan,
         t.task_unit_fact,
         ss.status_name,
         t.task_out,
         p.project_name,
         ct.contract_number,
         dw.daily_work_date,
         u.user_id,
         us.user_id
HAVING COUNT(*) > 0
ORDER BY u.user_fullname;';

    EXECUTE '
    CREATE MATERIALIZED VIEW collection_user_state_sum_intensity_super AS
    SELECT row_number() over ()    as id,
           SUM(dw.daily_intensity) AS total_intensity,
           u.user_id_number,
           ust.user_stage_type_name,
           dw.daily_work_date
    FROM public.daily_work dw
             JOIN public.user_stage_daily usd ON usd.daily_work_id = dw.daily_work_id
             JOIN public.user_stage us ON us.user_stage_id = usd.user_stage_id
             JOIN public.user_stage_type ust ON ust.user_stage_type_id = us.user_stage_type_id
             JOIN public.user u ON u.user_id = us.user_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
    group by u.user_id_number,
             ust.user_stage_type_name,
             dw.daily_work_date;';

    EXECUTE '
    CREATE INDEX IF NOT EXISTS idx_npi_uid_stage_date ON public.non_project_intensity (user_id_number, user_stage_type_name, daily_work_date);
    create unique index if not exists non_project_intensity_id_index on public.non_project_intensity (id);

    CREATE INDEX IF NOT EXISTS idx_sbutsp_user_task_stage_date ON public.sum_by_user_task_stage_period (user_fullname, task_number, stage_type_name, daily_work_date);
    create unique index if not exists sum_by_user_task_stage_period_id_index on public.sum_by_user_task_stage_period (id);

    CREATE INDEX IF NOT EXISTS idx_task_intensity_tid_stage_date ON public.task_intensity (task_id, stage_type_name, daily_work_date);
    CREATE INDEX IF NOT EXISTS idx_task_intensity_tid_stage ON public.task_intensity (task_id, stage_type_name);
    create unique index if not exists task_intensity_id_index on public.task_intensity (id);

    CREATE INDEX IF NOT EXISTS idx_cwbut_date_user ON public.collection_work_book_user_tasks (daily_work_date, user_id);
    CREATE INDEX IF NOT EXISTS idx_cwbut_date_user_us ON public.collection_work_book_user_tasks (daily_work_date, us_user_id);

    CREATE INDEX IF NOT EXISTS idx_cusssis_uid_stage_date ON public.collection_user_state_sum_intensity_super (user_id_number, user_stage_type_name, daily_work_date);
    create unique index if not exists collection_user_state_sum_intensity_super_id_index on public.collection_user_state_sum_intensity_super (id);';

END;
$$ LANGUAGE plpgsql;

SELECT refresh_materialized_views_common();


CREATE VIEW collection_user_state_sum_intensity_latest_super AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       u.user_id_number,
       ust.user_stage_type_name,
       dw.daily_work_date
FROM public.daily_work dw
         JOIN public.user_stage_daily usd ON usd.daily_work_id = dw.daily_work_id
         JOIN public.user_stage us ON us.user_stage_id = usd.user_stage_id
         JOIN public.user_stage_type ust ON ust.user_stage_type_id = us.user_stage_type_id
         JOIN public.user u ON u.user_id = us.user_id
group by u.user_id_number,
         ust.user_stage_type_name,
         dw.daily_work_date;

CREATE VIEW collection_work_book_user_tasks_latest AS
SELECT row_number() over () as id,
       u.user_id_number,
       u.user_fullname,
       cr.customer_name,
       r.request_number,
       t.task_number,
       t.task_pa_intensity,
       t.task_tz_intensity,
       tu.task_uom_name,
       t.task_unit_plan,
       t.task_unit_fact,
       ss.status_name,
       t.task_out,
       p.project_name,
       ct.contract_number,
       dw.daily_work_date,
       u.user_id,
       us.user_id           as us_user_id
FROM public.task t
         JOIN public.stage s ON s.task_id = t.task_id
         LEFT JOIN public.task_uom tu ON tu.task_uom_id = t.task_uom_id
         JOIN public.project p ON p.project_id = t.project_id
         JOIN public.contract_project cp ON cp.project_id = p.project_id
         JOIN public.contract ct ON ct.contract_id = cp.contract_id
         JOIN public.status ss ON ss.status_id = t.status_id
         JOIN public.stage_daily sd ON sd.stage_id = s.stage_id
         JOIN public.daily_work dw ON dw.daily_work_id = sd.daily_work_id
         JOIN public.user u ON u.user_id = dw.user_id
         LEFT JOIN public.user_subordination us ON us.user_sub_id = u.user_id
         LEFT JOIN public.request r ON r.request_id = t.request_id
         JOIN public.customer cr ON cr.customer_id = ct.customer_id
GROUP BY u.user_id_number,
         u.user_fullname,
         cr.customer_name,
         r.request_number,
         t.task_number,
         t.task_pa_intensity,
         t.task_tz_intensity,
         tu.task_uom_name,
         t.task_unit_plan,
         t.task_unit_fact,
         ss.status_name,
         t.task_out,
         p.project_name,
         ct.contract_number,
         dw.daily_work_date,
         u.user_id,
         us.user_id
HAVING COUNT(*) > 0
ORDER BY u.user_fullname;










