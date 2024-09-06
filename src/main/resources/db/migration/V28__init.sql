CREATE VIEW timesheet_task_view AS
SELECT task_number, s.status_name, u.user_id_number
FROM public.task t
         join public.task_executor te on te.task_id = t.task_id
         join public.user u on u.user_id = te.user_id
         join public.status s on s.status_id = t.status_id