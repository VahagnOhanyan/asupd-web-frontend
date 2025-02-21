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
     public.project_manager AS pm ON pm.project_id = p.project_id
GROUP BY u.user_id_number,
         p.project_id,
         dw.daily_work_date,
         pm.user_id;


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
     public.request r on r.request_id = t.request_id
GROUP BY u.user_id_number,
         r.request_id,
         dw.daily_work_date,
         pm.user_id
