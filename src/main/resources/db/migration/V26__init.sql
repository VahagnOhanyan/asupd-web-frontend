CREATE VIEW request_view AS
SELECT row_number() OVER(ORDER BY t.task_number), t.task_number, t.request_id, t.task_name, ta.tech_act_number, to_char(t.req_date_start, 'DD.MM.YYYY') req_start, to_char(t.req_date_end, 'DD.MM.YYYY') req_end,
       to_char(min(dw.daily_work_date), 'DD.MM.YYYY') min_start, t.req_date_start-min(dw.daily_work_date) delta_start, to_char(max(dw.daily_work_date), 'DD.MM.YYYY') max_start,
       t.req_date_end-max(dw.daily_work_date) delta_end, s.status_name, t.task_unit_plan,
       t.task_unit_fact, (round(t.task_unit_fact/nullif(t.task_unit_plan, 0), 2))*100 vip,
       t.task_pa_intensity, t.task_tz_intensity, round(t.task_tz_intensity/nullif(t.task_pa_intensity, 0), 2) KaPe,
       sum(dw.daily_intensity),
       (CASE WHEN t.task_out = false THEN 0
             ELSE t.task_pa_intensity
           END) outsource,
       (CASE WHEN t.task_out = false THEN round(t.task_tz_intensity/nullif(sum(dw.daily_intensity), 0), 2)
             ELSE round(t.task_tz_intensity/(nullif(sum(dw.daily_intensity), 0)+t.task_pa_intensity), 2)
           END) effect,
       (CASE WHEN t.task_out = false THEN t.task_tz_intensity-sum(dw.daily_intensity)
             ELSE t.task_tz_intensity-sum(dw.daily_intensity)-t.task_pa_intensity
           END) delta FROM public.task t
                               join public.status s on s.status_id = t.status_id
                               left join public.stage st on st.task_id = t.task_id
                               left join public.stage_daily sd on sd.stage_id = st.stage_id
                               left join public.daily_work dw on dw.daily_work_id = sd.daily_work_id
                               left join public.tech_act ta on ta.tech_act_id = t.tech_act_id
GROUP BY t.task_number, request_id, t.task_name, ta.tech_act_number, s.status_name, t.task_unit_plan, t.task_unit_fact, t.task_pa_intensity, t.task_tz_intensity, t.req_date_start, t.req_date_end, t.task_out
ORDER BY t.task_number