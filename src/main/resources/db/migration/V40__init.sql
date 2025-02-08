CREATE MATERIALIZED VIEW resource_report_customer_contract_project_activity_ls AS
SELECT row_number() over ()    as id,
       c.customer_name,
       ct.contract_number,
       p.project_name,
       p.project_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       u.user_id,
       us.user_id as user_id_us
FROM public.daily_work dw
         JOIN
     public.stage_daily sd
     ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.stage s
     ON s.stage_id = sd.stage_id
         JOIN
     public.task t
     ON t.task_id = s.task_id
         JOIN
     public.project p
     ON p.project_id = t.project_id
         JOIN
     public.customer c
     ON c.customer_id = p.customer_id
         JOIN
     public.contract_project cp
     ON cp.project_id = p.project_id
         JOIN
     public.contract ct
     ON ct.contract_id = cp.contract_id
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         LEFT JOIN
     public.user_subordination us
     ON us.user_sub_id = u.user_id
GROUP BY c.customer_name,
         ct.contract_number,
         p.project_name,
         p.project_id,
         dw.daily_work_date,
         u.user_id,
         us.user_id
ORDER BY c.customer_name,
         ct.contract_number;

CREATE MATERIALIZED VIEW resource_report_customer_contract_project_activity_req_ls AS
SELECT row_number() over ()    as id,
       c.customer_name,
       ct.contract_number,
       r.request_number,
       r.request_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       u.user_id,
       us.user_id as user_id_us
FROM public.daily_work dw
         JOIN
     public.stage_daily sd
     ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.stage s
     ON s.stage_id = sd.stage_id
         JOIN
     public.task t
     ON t.task_id = s.task_id
         JOIN
     public.request r
     ON r.request_id = t.request_id
         JOIN
     public.contract ct
     ON ct.contract_id = r.contract_id
         JOIN
     public.customer c
     ON c.customer_id = ct.customer_id
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         LEFT JOIN
     public.user_subordination us
     ON us.user_sub_id = u.user_id
GROUP BY c.customer_name,
         ct.contract_number,
         r.request_number,
         r.request_id,
         dw.daily_work_date,
         u.user_id,
         us.user_id
ORDER BY c.customer_name,
         ct.contract_number;
