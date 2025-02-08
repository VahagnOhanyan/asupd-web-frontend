CREATE MATERIALIZED VIEW collection_work_book_sum_intensity_super AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       t.task_number,
       st.stage_type_name,
       dw.daily_work_date
FROM public.daily_work dw
         JOIN
     public.stage_daily sd
     ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.stage s
     ON s.stage_id = sd.stage_id
         JOIN
     public.stage_type st
     ON st.stage_type_id = s.stage_type_id
         JOIN
     public.task t
     ON t.task_id = s.task_id
GROUP BY t.task_number,
         st.stage_type_name,
         dw.daily_work_date;

CREATE MATERIALIZED VIEW collection_work_book_sum_intensity_ls AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       t.task_number,
       st.stage_type_name,
       dw.daily_work_date,
       u.user_id,
       us.user_id              as us_user_id
FROM public.daily_work dw
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         JOIN
     public.stage_daily sd
     ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.stage s
     ON s.stage_id = sd.stage_id
         JOIN
     public.stage_type st
     ON st.stage_type_id = s.stage_type_id
         JOIN
     public.task t
     ON t.task_id = s.task_id
         LEFT JOIN public.user_subordination us
                   ON us.user_sub_id = u.user_id
GROUP BY t.task_number,
         st.stage_type_name,
         dw.daily_work_date,
         u.user_id,
         us.user_id;


CREATE MATERIALIZED VIEW collection_work_book_task_super AS
SELECT row_number() over () as id,
       cr.customer_name,
       r.request_number,
       ta.tech_act_number,
       t.task_number,
       t.task_pa_intensity,
       t.task_tz_intensity,
       tu.task_uom_name,
       t.task_unit_plan,
       t.task_unit_fact,
       ss.status_name,
       t.task_out,
       p.project_name,
       ct.contract_number,
       dw.daily_work_date
FROM public.task t
         JOIN
     public.stage s
     ON s.task_id = t.task_id
         LEFT JOIN
     public.tech_act ta
     ON ta.tech_act_id = t.tech_act_id
         LEFT JOIN
     public.task_uom tu
     ON tu.task_uom_id = t.task_uom_id
         JOIN
     public.project p
     ON p.project_id = t.project_id
         JOIN
     public.contract_project cp
     ON cp.project_id = p.project_id
         JOIN
     public.contract ct
     ON ct.contract_id = cp.contract_id
         JOIN
     public.status ss
     ON ss.status_id = t.status_id
         JOIN
     public.stage_daily sd
     ON sd.stage_id = s.stage_id
         JOIN
     public.daily_work dw
     ON dw.daily_work_id = sd.daily_work_id
         LEFT JOIN
     public.request r
     ON r.request_id = t.request_id
         JOIN
     public.customer cr
     ON cr.customer_id = ct.customer_id
GROUP BY cr.customer_name,
         r.request_number,
         ta.tech_act_number,
         t.task_number,
         t.task_pa_intensity,
         t.task_tz_intensity,
         tu.task_uom_name,
         t.task_unit_plan,
         t.task_unit_fact,
         ss.status_name,
         t.task_out,
         p.project_name,
         ct.contract_number,
         dw.daily_work_date
HAVING COUNT(t.task_id) >= 1
ORDER BY t.task_number;

CREATE MATERIALIZED VIEW collection_work_book_task_ls AS
SELECT row_number() over () as id,
       cr.customer_name,
       r.request_number,
       ta.tech_act_number,
       t.task_number,
       t.task_pa_intensity,
       t.task_tz_intensity,
       tu.task_uom_name,
       t.task_unit_plan,
       t.task_unit_fact,
       ss.status_name,
       t.task_out,
       p.project_name,
       ct.contract_number,
       dw.daily_work_date,
       u.user_id,
       us.user_id           as us_user_id
FROM public.task t
         JOIN
     public.stage s
     ON s.task_id = t.task_id
         LEFT JOIN
     public.tech_act ta
     ON ta.tech_act_id = t.tech_act_id
         LEFT JOIN
     public.task_uom tu
     ON tu.task_uom_id = t.task_uom_id
         JOIN
     public.project p
     ON p.project_id = t.project_id
         JOIN
     public.contract_project cp
     ON cp.project_id = p.project_id
         JOIN
     public.contract ct
     ON ct.contract_id = cp.contract_id
         JOIN
     public.status ss
     ON ss.status_id = t.status_id
         JOIN
     public.stage_daily sd
     ON sd.stage_id = s.stage_id
         JOIN
     public.daily_work dw
     ON dw.daily_work_id = sd.daily_work_id
         LEFT JOIN
     public.request r
     ON r.request_id = t.request_id
         JOIN
     public.customer cr
     ON cr.customer_id = ct.customer_id
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         LEFT JOIN
     public.user_subordination us
     ON us.user_sub_id = u.user_id
GROUP BY cr.customer_name,
         r.request_number,
         ta.tech_act_number,
         t.task_number,
         t.task_pa_intensity,
         t.task_tz_intensity,
         tu.task_uom_name,
         t.task_unit_plan,
         t.task_unit_fact,
         ss.status_name,
         t.task_out,
         p.project_name,
         ct.contract_number,
         dw.daily_work_date,
         u.user_id,
         us.user_id
HAVING COUNT(t.task_id) >= 1
ORDER BY t.task_number;


CREATE MATERIALIZED VIEW collection_work_book_sum_intensity_user AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       t.task_number,
       st.stage_type_name,
       dw.daily_work_date,
       u.user_fullname
FROM public.daily_work dw
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         JOIN
     public.stage_daily sd
     ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.stage s
     ON s.stage_id = sd.stage_id
         JOIN
     public.stage_type st
     ON st.stage_type_id = s.stage_type_id
         JOIN
     public.task t
     ON t.task_id = s.task_id
GROUP BY t.task_number,
         st.stage_type_name,
         dw.daily_work_date,
         u.user_fullname;


CREATE MATERIALIZED VIEW collection_work_book_task_user AS
SELECT row_number() over () as id,
       cr.customer_name,
       r.request_number,
       ta.tech_act_number,
       t.task_number,
       t.task_pa_intensity,
       t.task_tz_intensity,
       tu.task_uom_name,
       t.task_unit_plan,
       t.task_unit_fact,
       ss.status_name,
       t.task_out,
       p.project_name,
       ct.contract_number,
       dw.daily_work_date,
       u.user_fullname
FROM public.task t
         JOIN
     public.stage s
     ON s.task_id = t.task_id
         LEFT JOIN
     public.tech_act ta ON ta.tech_act_id = t.tech_act_id
         LEFT JOIN
     public.task_uom tu
     ON tu.task_uom_id = t.task_uom_id
         JOIN
     public.project p
     ON p.project_id = t.project_id
         JOIN
     public.contract_project cp
     ON cp.project_id = p.project_id
         JOIN
     public.contract ct
     ON ct.contract_id = cp.contract_id
         JOIN
     public.status ss
     ON ss.status_id = t.status_id
         JOIN
     public.stage_daily sd
     ON sd.stage_id = s.stage_id
         JOIN
     public.daily_work dw
     ON dw.daily_work_id = sd.daily_work_id
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         LEFT JOIN
     public.request r
     ON r.request_id = t.request_id
         JOIN
     public.customer cr
     ON cr.customer_id = ct.customer_id
GROUP BY cr.customer_name,
         r.request_number,
         ta.tech_act_number,
         t.task_number,
         t.task_pa_intensity,
         t.task_tz_intensity,
         tu.task_uom_name,
         t.task_unit_plan,
         t.task_unit_fact,
         ss.status_name,
         t.task_out,
         p.project_name,
         ct.contract_number,
         dw.daily_work_date,
         u.user_fullname
HAVING COUNT(t.task_id) >= 1
ORDER BY t.task_number;





