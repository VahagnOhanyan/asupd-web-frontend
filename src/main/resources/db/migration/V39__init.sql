CREATE MATERIALIZED VIEW resource_report_customer_contract_project_activity_pm AS
SELECT row_number() over ()    as id,
       c.customer_name,
       ct.contract_number,
       p.project_name,
       p.project_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       pm.user_id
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
     public.project_manager pm
     ON pm.project_id = p.project_id
         JOIN
     public.customer c
     ON c.customer_id = p.customer_id
         JOIN
     public.contract_project cp
     ON cp.project_id = p.project_id
         JOIN
     public.contract ct
     ON ct.contract_id = cp.contract_id
GROUP BY c.customer_name,
         ct.contract_number,
         p.project_name,
         p.project_id,
         dw.daily_work_date,
         pm.user_id
ORDER BY c.customer_name,
         ct.contract_number;

CREATE MATERIALIZED VIEW resource_report_customer_contract_project_activity_req_pm AS
SELECT row_number() over ()    as id,
       c.customer_name,
       ct.contract_number,
       r.request_number,
       r.request_id,
       SUM(dw.daily_intensity) AS total_intensity,
       CASE
           WHEN r.request_number ~ E'^\d+$' THEN CAST(r.request_number AS INTEGER)
           ELSE 0
           END                 AS sort,
       dw.daily_work_date,
       pm.user_id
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
     public.project_manager pm
     ON pm.project_id = p.project_id
         JOIN
     public.request r
     ON r.request_id = t.request_id
         JOIN
     public.contract ct
     ON ct.contract_id = r.contract_id
         JOIN
     public.customer c
     ON c.customer_id = ct.customer_id
GROUP BY c.customer_name,
         ct.contract_number,
         r.request_number,
         r.request_id,
         dw.daily_work_date,
         pm.user_id
ORDER BY c.customer_name,
         ct.contract_number,
         sort;

