CREATE VIEW view_timesheet_non_project_intensity AS
SELECT row_number() over () as id,
       'Не проектная',
       u.user_id_number,
       us.user_stage_id,
       ust.user_stage_type_id,
       dw.daily_work_date,
       sum(dw.daily_intensity)
FROM public.user_stage us
         join public.user_stage_type ust on ust.user_stage_type_id = us.user_stage_type_id
         join public.user_stage_daily usd on usd.user_stage_id = us.user_stage_id
         join public.daily_work dw on dw.daily_work_id = usd.daily_work_id
         join public.user u on u.user_id = dw.user_id
group by u.user_id_number,
         us.user_stage_id,
         ust.user_stage_type_id,
         dw.daily_work_date