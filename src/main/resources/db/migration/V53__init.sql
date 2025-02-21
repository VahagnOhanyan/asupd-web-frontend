CREATE MATERIALIZED VIEW cross_tab_time_sheet_project_export AS
SELECT *
FROM crosstab(
             'SELECT ROW_NUMBER() OVER () AS id,
                     s.stage_id,
                     t.task_number,
                     st.stage_type_name,
                     ''Загр. врем. отключена'' AS stage_note,
                     u.user_id_number,
                     dw.daily_work_date,
                     dw.day_num,
                     SUM(dw.daily_intensity)
              FROM public.stage s
              JOIN public.task t ON t.task_id = s.task_id
              JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id
              JOIN public.stage_daily sd ON sd.stage_id = s.stage_id
              JOIN public.daily_work dw ON dw.daily_work_id = sd.daily_work_id
              JOIN public.user u ON u.user_id = dw.user_id
              GROUP BY s.stage_id, t.task_number, st.stage_type_name, u.user_id_number, dw.daily_work_date, dw.day_num
              ORDER BY t.task_number, s.stage_id, dw.day_num',
             'SELECT generate_series(1,31) AS day_num'
     ) AS pivot_table (
                       id INTEGER,
                       stage_id INTEGER,
                       task_number TEXT,
                       stage_type_name TEXT,
                       stage_note TEXT,
                       user_id_number TEXT,
                       daily_work_date date,
                       day1 NUMERIC, day2 NUMERIC, day3 NUMERIC, day4 NUMERIC, day5 NUMERIC,
                       day6 NUMERIC, day7 NUMERIC, day8 NUMERIC, day9 NUMERIC, day10 NUMERIC,
                       day11 NUMERIC, day12 NUMERIC, day13 NUMERIC, day14 NUMERIC, day15 NUMERIC,
                       day16 NUMERIC, day17 NUMERIC, day18 NUMERIC, day19 NUMERIC, day20 NUMERIC,
                       day21 NUMERIC, day22 NUMERIC, day23 NUMERIC, day24 NUMERIC, day25 NUMERIC,
                       day26 NUMERIC, day27 NUMERIC, day28 NUMERIC, day29 NUMERIC, day30 NUMERIC,
                       day31 NUMERIC
    );

CREATE INDEX IF NOT EXISTS idx_cross_tab_time_sheet_project_export
    ON public.cross_tab_time_sheet_project_export(user_id_number, daily_work_date);



CREATE MATERIALIZED VIEW cross_tab_time_sheet_non_project_export AS
SELECT *
FROM crosstab(
             'SELECT ROW_NUMBER() OVER () AS id,
                     us.user_stage_id,
                     ''Не проектная'' AS user_task,
                     ust.user_stage_type_name,
                     ''Загр. врем. отключена'' AS stage_note,
                     u.user_id_number,
                     dw.daily_work_date,
                     dw.day_num,
                     dw.daily_intensity
              FROM public.user_stage us
              JOIN public.user_stage_type ust ON ust.user_stage_type_id = us.user_stage_type_id
              JOIN public.user_stage_daily usd ON usd.user_stage_id = us.user_stage_id
              JOIN public.daily_work dw ON dw.daily_work_id = usd.daily_work_id
              JOIN public.user u ON u.user_id = dw.user_id
              LEFT JOIN public.user_stage_note stn ON stn.user_stage_id = us.user_stage_id
              group by  us.user_stage_id, user_task, ust.user_stage_type_name,u.user_id_number,dw.daily_work_date, dw.day_num,dw.daily_intensity
              ORDER BY us.user_stage_id',
             'SELECT generate_series(1,31) AS day_num'
     ) AS pivot_table (
                       id INTEGER,
                       user_stage_id INTEGER,
                       user_task TEXT,
                       stage_type_name TEXT,
                       stage_note TEXT,
                       user_id_number TEXT,
                       daily_work_date date,
                       day1 NUMERIC, day2 NUMERIC, day3 NUMERIC, day4 NUMERIC, day5 NUMERIC,
                       day6 NUMERIC, day7 NUMERIC, day8 NUMERIC, day9 NUMERIC, day10 NUMERIC,
                       day11 NUMERIC, day12 NUMERIC, day13 NUMERIC, day14 NUMERIC, day15 NUMERIC,
                       day16 NUMERIC, day17 NUMERIC, day18 NUMERIC, day19 NUMERIC, day20 NUMERIC,
                       day21 NUMERIC, day22 NUMERIC, day23 NUMERIC, day24 NUMERIC, day25 NUMERIC,
                       day26 NUMERIC, day27 NUMERIC, day28 NUMERIC, day29 NUMERIC, day30 NUMERIC,
                       day31 NUMERIC
    );

CREATE INDEX IF NOT EXISTS idx_cross_tab_time_sheet_non_project_export
    ON public.cross_tab_time_sheet_non_project_export(user_id_number, daily_work_date);


CREATE MATERIALIZED VIEW intensity_ratio AS
SELECT row_number() over () as id,
       t.task_number,
       ROUND(t.task_tz_intensity / NULLIF((t.task_pa_intensity + SUM(dw.daily_intensity)), 0), 1) AS intensity_ratio,
       t.task_tz_intensity, sum(dw.daily_intensity), t.task_out, t.task_pa_intensity
FROM public.stage s
         JOIN public.task t ON t.task_id = s.task_id
         JOIN public.stage_daily sd ON sd.stage_id = s.stage_id
         JOIN public.daily_work dw ON dw.daily_work_id = sd.daily_work_id
GROUP BY t.task_number, t.task_tz_intensity, t.task_out, t.task_pa_intensity;

CREATE INDEX IF NOT EXISTS idx_intensity_ratio
    ON public.intensity_ratio(task_number);


CREATE MATERIALIZED VIEW time_sheet_export_full_info AS
SELECT row_number() over ()                                                                          as id,
       r.request_number,
       t.task_number,
       SUM(dw.daily_intensity)                                                                      AS total_intensity,
       sts.status_name,
       cus.customer_name,
       CONCAT(cus.customer_name, ', ', t.task_number, ', ', r.request_number, ', ', sts.status_name) AS full_info,
       u.user_id_number,
       dw.daily_work_date
FROM public.task t
         JOIN public.stage s ON s.task_id = t.task_id
         LEFT JOIN public.request r ON r.request_id = t.request_id
         LEFT JOIN public.project p ON p.project_id = t.project_id
         left JOIN public.customer cus ON cus.customer_id = p.customer_id
         JOIN public.status sts ON sts.status_id = t.status_id
         JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id
         JOIN public.stage_daily sd ON sd.stage_id = s.stage_id
         JOIN public.daily_work dw ON dw.daily_work_id = sd.daily_work_id
         JOIN public.user u ON u.user_id = dw.user_id
GROUP BY r.request_number, t.task_number, sts.status_name, cus.customer_name, u.user_id_number,
         dw.daily_work_date;


CREATE INDEX IF NOT EXISTS idx_time_sheet_export_full_info
    ON public.time_sheet_export_full_info(user_id_number);

create unique index if not exists cross_tab_time_sheet_project_export_id_index on public.cross_tab_time_sheet_project_export (id);
create unique index if not exists cross_tab_time_sheet_non_project_export_id_index on public.cross_tab_time_sheet_non_project_export (id);
create unique index if not exists intensity_ratio_id_index on public.intensity_ratio (id);
create unique index if not exists time_sheet_export_full_info_id_index on public.time_sheet_export_full_info (id);
