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
group by task_number, stage_type_name, user_fullname, daily_work_date