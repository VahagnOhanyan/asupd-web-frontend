CREATE VIEW view_timesheet_task_intensity AS
SELECT row_number() over (order by t.task_number) as id,
       t.task_number,
       u.user_id_number,
       s.stage_id,
       sd.stage_daily_id,
       s.stage_type_id,
       dw.daily_work_date,
       sum(dw.daily_intensity)
FROM public.stage s
         join public.task t on t.task_id = s.task_id
         join public.stage_type st on st.stage_type_id = s.stage_type_id
         join public.stage_daily sd on sd.stage_id = s.stage_id
         join public.daily_work dw on dw.daily_work_id = sd.daily_work_id
         join public.user u on u.user_id = dw.user_id
group by t.task_number,
         u.user_id_number,
         s.stage_id,
         sd.stage_daily_id,
         s.stage_type_id,
         dw.daily_work_date
ORDER BY t.task_number