CREATE VIEW resource_report_contract_customer_pm AS
SELECT row_number() over () as id,
       c.contract_number,
       cr.customer_name,
       dw.daily_work_date,
       pm.user_id
FROM public.contract c
         JOIN public.customer cr
              ON cr.customer_id = c.customer_id
         JOIN public.contract_project cp
              ON cp.contract_id = c.contract_id
         JOIN public.project p
              ON p.project_id = cp.project_id
         JOIN public.project_manager pm
              ON pm.project_id = p.project_id
         JOIN public.task t
              ON t.project_id = p.project_id
         JOIN public.stage s
              ON s.task_id = t.task_id
         JOIN public.stage_daily sd
              ON sd.stage_id = s.stage_id
         JOIN public.daily_work dw
              ON dw.daily_work_id = sd.daily_work_id
GROUP BY pm.user_id,
         c.contract_number,
         cr.customer_name,
         dw.daily_work_date
ORDER BY cr.customer_name, c.contract_number;

CREATE VIEW resource_report_project_pm AS
SELECT row_number() over () as id,
       cr.customer_name,
       c.contract_number,
       p.project_name,
       p.project_id,
       dw.daily_work_date,
       pm.user_id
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
     public.project_manager pm
     ON pm.project_id = p.project_id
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
GROUP BY cr.customer_name,
         c.contract_number,
         p.project_name,
         p.project_id,
         dw.daily_work_date,
         pm.user_id
ORDER BY cr.customer_name,
         c.contract_number,
         p.project_name,
         p.project_id;

CREATE VIEW resource_report_request_pm AS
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
       pm.user_id
FROM public.request r
         JOIN
     public.contract c
     ON c.contract_id = r.contract_id
         JOIN
     public.contract_project cp
     ON cp.contract_id = c.contract_id
         JOIN
     public.project p
     ON p.project_id = cp.project_id
         JOIN
     public.project_manager pm
     ON pm.project_id = p.project_id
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
GROUP BY dw.daily_work_date,
         pm.user_id,
         cr.customer_name,
         c.contract_number,
         r.request_number,
         r.request_id
ORDER BY cr.customer_name,
         c.contract_number,
         sort,
         r.request_number;


CREATE VIEW resource_report_activity_pm AS
SELECT row_number() over ()    as id,
       u.user_id_number,
       p.project_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       pm.user_id
FROM public.daily_work AS dw
         JOIN
     public.stage_daily AS sd ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.user AS u ON u.user_id = dw.user_id
         JOIN
     public.stage AS s ON s.stage_id = sd.stage_id
         JOIN
     public.task AS t ON t.task_id = s.task_id
         JOIN
     public.project AS p ON p.project_id = t.project_id
         JOIN
     public.project_manager AS pm ON pm.project_id = p.project_id
GROUP BY u.user_id_number,
         p.project_id,
         dw.daily_work_date,
         pm.user_id;

CREATE VIEW resource_report_activity_req_pm AS
SELECT row_number() over ()    as id,
       u.user_id_number,
       r.request_id,
       SUM(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date,
       pm.user_id
FROM public.daily_work AS dw
         JOIN
     public.stage_daily AS sd ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.user AS u ON u.user_id = dw.user_id
         JOIN
     public.stage AS s ON s.stage_id = sd.stage_id
         JOIN
     public.task AS t ON t.task_id = s.task_id
         JOIN
     public.project AS p ON p.project_id = t.project_id
         JOIN
     public.project_manager AS pm ON pm.project_id = p.project_id
         JOIN
     public.request r on r.request_id = t.request_id
GROUP BY u.user_id_number,
         r.request_id,
         dw.daily_work_date,
         pm.user_id;


CREATE VIEW collection_user_state_users_pm AS
SELECT row_number() over () as id,
       u.user_id_number,
       u.user_fullname,
       dw.daily_work_date,
       pm.user_id
FROM public.user AS u
         JOIN
     public.daily_work AS dw ON dw.user_id = u.user_id
         JOIN
     public.stage_daily AS sd ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.stage AS s ON s.stage_id = sd.stage_id
         JOIN
     public.task AS t ON t.task_id = s.task_id
         JOIN
     public.project AS p ON p.project_id = t.project_id
         JOIN
     public.project_manager AS pm ON pm.project_id = p.project_id
GROUP BY u.user_id_number,
         u.user_fullname,
         dw.daily_work_date,
         pm.user_id
HAVING COUNT(u.user_id) >= 1
ORDER BY u.user_fullname;










