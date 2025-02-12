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
     ON p.project_id = t.project_id
GROUP BY u.user_id_number,
         p.project_id,
         dw.daily_work_date, u.user_fullname
ORDER BY u.user_fullname;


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
     ON r.request_id = t.request_id
GROUP BY u.user_id_number,
         r.request_id,
         dw.daily_work_date, u.user_fullname
ORDER BY u.user_fullname;