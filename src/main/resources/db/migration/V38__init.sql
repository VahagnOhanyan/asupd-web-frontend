CREATE VIEW resource_report_approved_super AS
SELECT row_number() over ()                   as id,
       u.user_fullname,
       TO_CHAR(dw.daily_work_date, 'MM-YYYY') AS work_month_year,
       ca.sheet_month,
       ca.sheet_year,
       ca.lead_approve,
       ca.dep_head_approve,
       ca.manager_approve,
       dw.daily_work_date
FROM public.user u
         JOIN
     public.daily_work dw
     ON dw.user_id = u.user_id
         LEFT JOIN
     public.current_approve ca
     ON ca.user_id = u.user_id
         AND ca.sheet_month = EXTRACT(MONTH FROM dw.daily_work_date)::TEXT
         AND ca.sheet_year = EXTRACT(YEAR FROM dw.daily_work_date)::TEXT
GROUP BY u.user_fullname,
         TO_CHAR(dw.daily_work_date, 'MM-YYYY'),
         ca.sheet_month,
         ca.sheet_year,
         ca.lead_approve,
         ca.dep_head_approve,
         ca.manager_approve,
         dw.daily_work_date
ORDER BY u.user_fullname;

CREATE VIEW resource_report_approved_active_super AS
SELECT row_number() over ()                as id,
       u.user_fullname,
       TO_CHAR(dw.daily_work_date, 'MM')   AS work_month,
       TO_CHAR(dw.daily_work_date, 'YYYY') AS work_year,
       dw.daily_work_date
FROM public.user u
         JOIN
     public.daily_work dw
     ON dw.user_id = u.user_id
         JOIN
     public.user_activity ua
     ON ua.user_activity_id = u.user_activity_id
         AND ua.user_activity_name = 'Активен'
GROUP BY u.user_fullname,
         TO_CHAR(dw.daily_work_date, 'MM'),
         TO_CHAR(dw.daily_work_date, 'YYYY'),
         dw.daily_work_date
ORDER BY u.user_fullname,
         TO_CHAR(dw.daily_work_date, 'YYYY'),
         TO_CHAR(dw.daily_work_date, 'MM');

CREATE VIEW resource_report_approved_pm AS
SELECT row_number() over ()                   as id,
       u.user_fullname,
       TO_CHAR(dw.daily_work_date, 'MM-YYYY') AS work_month_year,
       ca.sheet_month,
       ca.sheet_year,
       ca.lead_approve,
       ca.dep_head_approve,
       ca.manager_approve,
       dw.daily_work_date,
       pm.user_id
FROM public.user u
         JOIN
     public.daily_work dw
     ON dw.user_id = u.user_id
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
         LEFT JOIN
     public.current_approve ca
     ON ca.user_id = u.user_id
         AND ca.sheet_month = EXTRACT(MONTH FROM dw.daily_work_date)::TEXT
         AND ca.sheet_year = EXTRACT(YEAR FROM dw.daily_work_date)::TEXT
GROUP BY u.user_fullname,
         TO_CHAR(dw.daily_work_date, 'MM-YYYY'),
         ca.sheet_month,
         ca.sheet_year,
         ca.lead_approve,
         ca.dep_head_approve,
         ca.manager_approve,
         dw.daily_work_date,
         pm.user_id
ORDER BY u.user_fullname;

CREATE VIEW resource_report_approved_active_pm AS
SELECT row_number() over ()                as id,
       u.user_fullname,
       TO_CHAR(dw.daily_work_date, 'MM')   AS work_month,
       TO_CHAR(dw.daily_work_date, 'YYYY') AS work_year,
       dw.daily_work_date,
       pm.user_id
FROM public.user u
         JOIN
     public.daily_work dw
     ON dw.user_id = u.user_id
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
     public.user_activity ua
     ON ua.user_activity_id = u.user_activity_id
         AND ua.user_activity_name = 'Активен'
GROUP BY u.user_fullname,
         TO_CHAR(dw.daily_work_date, 'MM'),
         TO_CHAR(dw.daily_work_date, 'YYYY'),
         dw.daily_work_date,
         pm.user_id
ORDER BY u.user_fullname,
         TO_CHAR(dw.daily_work_date, 'YYYY'),
         TO_CHAR(dw.daily_work_date, 'MM');

CREATE VIEW resource_report_approved_ls AS
SELECT row_number() over ()                   as id,
       u.user_fullname,
       TO_CHAR(dw.daily_work_date, 'MM-YYYY') AS work_month_year,
       ca.sheet_month,
       ca.sheet_year,
       ca.lead_approve,
       ca.dep_head_approve,
       ca.manager_approve,
       dw.daily_work_date,
       u.user_id,
       us.user_id                             as us_user_id
FROM public.user u
         JOIN
     public.daily_work dw
     ON dw.user_id = u.user_id
         LEFT JOIN
     public.user_subordination us
     ON us.user_sub_id = u.user_id
         LEFT JOIN
     public.current_approve ca
     ON ca.user_id = u.user_id
         AND ca.sheet_month = TO_CHAR(dw.daily_work_date, 'MM')
         AND ca.sheet_year = TO_CHAR(dw.daily_work_date, 'YYYY')
GROUP BY u.user_fullname,
         TO_CHAR(dw.daily_work_date, 'MM-YYYY'),
         ca.sheet_month,
         ca.sheet_year,
         ca.lead_approve,
         ca.dep_head_approve,
         ca.manager_approve,
         dw.daily_work_date,
         u.user_id,
         us.user_id
ORDER BY u.user_fullname;

CREATE VIEW resource_report_approved_active_ls AS
SELECT row_number() over ()                as id,
       u.user_fullname,
       TO_CHAR(dw.daily_work_date, 'MM')   AS work_month,
       TO_CHAR(dw.daily_work_date, 'YYYY') AS work_year,
       dw.daily_work_date,
       u.user_id,
       us.user_id                          as us_user_id
FROM public.user u
         JOIN
     public.daily_work dw
     ON dw.user_id = u.user_id
         JOIN
     public.user_activity ua
     ON ua.user_activity_id = u.user_activity_id
         LEFT JOIN
     public.user_subordination us
     ON us.user_sub_id = u.user_id
         LEFT JOIN
     public.current_approve ca
     ON ca.user_id = u.user_id
         AND ca.sheet_month = TO_CHAR(dw.daily_work_date, 'MM')
         AND ca.sheet_year = TO_CHAR(dw.daily_work_date, 'YYYY')
WHERE ua.user_activity_name = 'Активен'
GROUP BY u.user_fullname,
         TO_CHAR(dw.daily_work_date, 'MM'),
         TO_CHAR(dw.daily_work_date, 'YYYY'),
         dw.daily_work_date,
         u.user_id,
         us.user_id
ORDER BY u.user_fullname,
         TO_CHAR(dw.daily_work_date, 'YYYY'),
         TO_CHAR(dw.daily_work_date, 'MM');

/*create unique index if not exists resource_report_approved_pm_id_index on public.resource_report_approved_pm (id);
create unique index if not exists resource_report_approved_active_pm_id_index on public.resource_report_approved_active_pm (id);
create unique index if not exists resource_report_approved_super_id_index on public.resource_report_approved_super (id);
create unique index if not exists resource_report_approved_active_super_id_index on public.resource_report_approved_active_super (id);
create unique index if not exists resource_report_approved_ls_id_index on public.resource_report_approved_ls (id);
create unique index if not exists resource_report_approved_active_ls_id_index on public.resource_report_approved_active_ls (id);*/