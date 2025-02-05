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
    dw.daily_work_date