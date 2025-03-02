CREATE OR REPLACE FUNCTION refresh_materialized_views()
    RETURNS VOID AS
$$
BEGIN
    -- Drop existing materialized views (to handle dynamic date filters)
    DROP MATERIALIZED VIEW IF EXISTS resource_report_activity;
    DROP MATERIALIZED VIEW IF EXISTS resource_report_activity_req;
    DROP VIEW IF EXISTS resource_report_activity_latest;
    DROP VIEW IF EXISTS resource_report_activity_req_latest;

    -- Recreate Materialized View for Past Dates
    EXECUTE '
     CREATE MATERIALIZED VIEW resource_report_activity AS
SELECT row_number() over ()    as id,
       u.user_id_number,
       p.project_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       u.user_fullname
FROM public.daily_work dw
         JOIN
     public.stage_daily sd
     ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         JOIN
     public.stage s
     ON s.stage_id = sd.stage_id
         JOIN
     public.task t
     ON t.task_id = s.task_id
         JOIN
     public.project p
     ON p.project_id = t.project_id ' ||
            ' where dw.daily_work_date < CURRENT_DATE
GROUP BY u.user_id_number,
         p.project_id,
         dw.daily_work_date, u.user_fullname
ORDER BY u.user_fullname;';

    EXECUTE '
CREATE MATERIALIZED VIEW resource_report_activity_req AS
SELECT row_number() over ()    as id,
       u.user_id_number,
       r.request_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       u.user_fullname
FROM public.daily_work dw
         JOIN
     public.stage_daily sd
     ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         JOIN
     public.stage s
     ON s.stage_id = sd.stage_id
         JOIN
     public.task t
     ON t.task_id = s.task_id
         JOIN
     public.request r
     ON r.request_id = t.request_id ' ||
            ' where dw.daily_work_date < CURRENT_DATE
GROUP BY u.user_id_number,
         r.request_id,
         dw.daily_work_date, u.user_fullname
ORDER BY u.user_fullname;';

    EXECUTE '
    create unique index if not exists resource_report_activity_id_index on public.resource_report_activity (id);
    create unique index if not exists resource_report_activity_req_id_index on public.resource_report_activity_req (id);';

END;
$$ LANGUAGE plpgsql;

SELECT refresh_materialized_views();

CREATE VIEW resource_report_activity_latest AS
SELECT row_number() over ()    as id,
       u.user_id_number,
       p.project_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       u.user_fullname
FROM public.daily_work dw
         JOIN
     public.stage_daily sd
     ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         JOIN
     public.stage s
     ON s.stage_id = sd.stage_id
         JOIN
     public.task t
     ON t.task_id = s.task_id
         JOIN
     public.project p
     ON p.project_id = t.project_id
GROUP BY u.user_id_number,
         p.project_id,
         dw.daily_work_date, u.user_fullname
ORDER BY u.user_fullname;

CREATE VIEW resource_report_activity_req_latest AS
SELECT row_number() over ()    as id,
       u.user_id_number,
       r.request_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       u.user_fullname
FROM public.daily_work dw
         JOIN
     public.stage_daily sd
     ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         JOIN
     public.stage s
     ON s.stage_id = sd.stage_id
         JOIN
     public.task t
     ON t.task_id = s.task_id
         JOIN
     public.request r
     ON r.request_id = t.request_id
GROUP BY u.user_id_number,
         r.request_id,
         dw.daily_work_date, u.user_fullname
ORDER BY u.user_fullname;




