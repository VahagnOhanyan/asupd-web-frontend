CREATE MATERIALIZED VIEW resource_report_activity_pm AS
SELECT row_number() over ()    as id,
       u.user_id_number,
       p.project_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       us.user_id
FROM public.user u
         JOIN public.user_subordination us ON us.user_sub_id = u.user_id
         JOIN daily_work dw on dw.user_id = u.user_id
         JOIN public.stage_daily AS sd
              ON sd.daily_work_id = dw.daily_work_id
         JOIN public.stage AS s
              ON s.stage_id = sd.stage_id
         JOIN public.task AS t
              ON t.task_id = s.task_id
         JOIN public.project AS p
              ON p.project_id = t.project_id
GROUP BY u.user_id_number, p.project_id, dw.daily_work_date,
         us.user_id
ORDER BY u.user_id_number;


CREATE MATERIALIZED VIEW resource_report_activity_req_pm AS
SELECT row_number() over ()    as id,
       u.user_id_number,
       r.request_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       us.user_id
FROM public.user u
         JOIN public.user_subordination us ON us.user_sub_id = u.user_id
         JOIN daily_work dw on dw.user_id = u.user_id
         JOIN public.stage_daily AS sd
              ON sd.daily_work_id = dw.daily_work_id
         JOIN public.stage AS s
              ON s.stage_id = sd.stage_id
         JOIN public.task AS t
              ON t.task_id = s.task_id
         JOIN public.request AS r
              ON r.request_id = t.request_id
GROUP BY u.user_id_number, r.request_id, dw.daily_work_date,
         us.user_id
ORDER BY u.user_id_number;
