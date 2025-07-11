-- 1. Drop the old materialized view (if you are OK with deleting its data)
DROP MATERIALIZED VIEW IF EXISTS tasks_all_user;

-- 2. Recreate it with the new query
CREATE MATERIALIZED VIEW tasks_all_user AS
SELECT row_number() OVER ()    AS                                         id,
       te.user_id              as                                         ute_user_id,
       t.user_id               as                                         t_user_id,
       t.task_id,
       cr.customer_name,
       ta.tech_act_number,
       t.task_number,
       t.task_name,
       sum(dw.daily_intensity) as                                         intensity,
       (CASE WHEN t.task_out = false THEN 0 ELSE t.task_pa_intensity END) outsource,
       min(dw.daily_work_date) as                                         start_date,
       max(dw.daily_work_date) as                                         end_date,
       t.task_pa_intensity,
       tu.task_uom_name,
       t.task_unit_plan,
       t.task_unit_fact,
       t.task_income_date,
       s.status_name,
       t.has_ind_plan
FROM public.task t
         join public.project p on p.project_id = t.project_id
         left join public.request r on r.request_id = t.request_id
         join public.customer cr on cr.customer_id = p.customer_id
         join public.contract_project cp on cp.project_id = p.project_id
         join public.contract c on c.contract_id = cp.contract_id
         join public.status s on s.status_id = t.status_id
         left join public.stage st on st.task_id = t.task_id
         left join public.stage_daily sd on sd.stage_id = st.stage_id
         left join public.daily_work dw on sd.daily_work_id = dw.daily_work_id
         left join public.task_executor te on te.task_id = t.task_id
         left join public.task_uom tu on tu.task_uom_id = t.task_uom_id
         left join public.tech_act ta on ta.tech_act_id = t.tech_act_id
GROUP BY te.user_id, t.user_id, t.task_id, cr.customer_name, ta.tech_act_number, t.task_number, t.task_name, t.task_pa_intensity,
         tu.task_uom_name, t.task_unit_plan, t.task_income_date, s.status_name, t.has_ind_plan
ORDER BY cr.customer_name, t.task_number

