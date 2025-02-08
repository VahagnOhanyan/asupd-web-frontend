CREATE MATERIALIZED VIEW resource_report_contract_customer_ls AS
SELECT row_number() over () as id,
       c.contract_number,
       cr.customer_name,
       dw.daily_work_date,
       u.user_id,
       us.user_id as user_id_us
FROM public.contract c
         JOIN
     public.customer cr
     ON cr.customer_id = c.customer_id
         JOIN
     public.contract_project cp
     ON cp.contract_id = c.contract_id
         JOIN
     public.project p
     ON p.project_id = cp.project_id
         JOIN
     public.task t
     ON t.project_id = p.project_id
         JOIN
     public.stage s
     ON s.task_id = t.task_id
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
     public.user_subordination us
     ON us.user_sub_id = u.user_id
GROUP BY c.contract_number,
         cr.customer_name,
         dw.daily_work_date,
         us.user_id,
         u.user_id
ORDER BY c.contract_number,
         cr.customer_name,
         dw.daily_work_date;

CREATE MATERIALIZED VIEW resource_report_project_ls AS
SELECT row_number() over () as id,
       cr.customer_name,
       c.contract_number,
       p.project_name,
       p.project_id,
       dw.daily_work_date,
       u.user_id,
       us.user_id as user_id_us
FROM public.contract c
         JOIN
     public.customer cr
     ON cr.customer_id = c.customer_id
         JOIN
     public.contract_project cp
     ON cp.contract_id = c.contract_id
         JOIN
     public.project p
     ON p.project_id = cp.project_id
         JOIN
     public.task t
     ON t.project_id = p.project_id
         JOIN
     public.stage s
     ON s.task_id = t.task_id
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
     public.user_subordination us
     ON us.user_sub_id = u.user_id
GROUP BY cr.customer_name,
         c.contract_number,
         p.project_name,
         p.project_id,
         dw.daily_work_date,
         us.user_id,
         u.user_id
ORDER BY cr.customer_name,
         c.contract_number;

CREATE MATERIALIZED VIEW resource_report_request_ls AS
SELECT row_number() over () as id,
       cr.customer_name,
       c.contract_number,
       r.request_number,
       r.request_id,
       CASE
           WHEN r.request_number ~ E'^\\d+$' THEN CAST(r.request_number AS INTEGER)
           ELSE 0
           END              AS sort,
       dw.daily_work_date,
       u.user_id,
       us.user_id as user_id_us
FROM public.request r
         JOIN
     public.contract c
     ON c.contract_id = r.contract_id
         JOIN
     public.customer cr
     ON cr.customer_id = c.customer_id
         JOIN
     public.task t
     ON t.request_id = r.request_id
         JOIN
     public.stage s
     ON s.task_id = t.task_id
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
     public.user_subordination us
     ON us.user_sub_id = u.user_id
GROUP BY cr.customer_name,
         c.contract_number,
         r.request_number,
         r.request_id,
         dw.daily_work_date,
         u.user_id,
         us.user_id
ORDER BY cr.customer_name,
         c.contract_number,
         sort,
         r.request_number;
