CREATE MATERIALIZED VIEW collection_user_state_sum_intensity_super AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       u.user_id_number,
       ust.user_stage_type_name,
       dw.daily_work_date
FROM public.daily_work dw
         JOIN public.user_stage_daily usd ON usd.daily_work_id = dw.daily_work_id
         JOIN public.user_stage us ON us.user_stage_id = usd.user_stage_id
         JOIN public.user_stage_type ust ON ust.user_stage_type_id = us.user_stage_type_id
         JOIN public.user u ON u.user_id = us.user_id
group by u.user_id_number,
         ust.user_stage_type_name,
         dw.daily_work_date;

CREATE MATERIALIZED VIEW collection_user_state_users_super AS
SELECT DISTINCT row_number() over () as id,
                u.user_id_number,
                u.user_fullname,
                dw.daily_work_date
FROM public.user u
         JOIN daily_work dw ON dw.user_id = u.user_id
ORDER BY u.user_fullname;

CREATE MATERIALIZED VIEW collection_user_state_users_pm AS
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

CREATE MATERIALIZED VIEW collection_user_state_users_ls AS
SELECT DISTINCT row_number() over () as id,
                u.user_id_number,
                u.user_fullname,
                dw.daily_work_date,
                u.user_id,
                us.user_id           as us_user_id
FROM public.user u
         LEFT JOIN public.user_subordination us ON us.user_sub_id = u.user_id
         JOIN daily_work dw ON dw.user_id = u.user_id
ORDER BY u.user_fullname;

CREATE MATERIALIZED VIEW collection_user_state_users_user AS
SELECT DISTINCT row_number() over () as id,
                u.user_id_number,
                u.user_fullname,
                dw.daily_work_date,
                u.user_id
FROM public.user u
         JOIN daily_work dw ON dw.user_id = u.user_id
ORDER BY u.user_fullname;

CREATE MATERIALIZED VIEW collection_user_state_sum_project_pm AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       u.user_id_number,
       st.stage_type_name,
       dw.daily_work_date,
       pm.user_id
FROM public.daily_work dw
         JOIN public.stage_daily sd ON sd.daily_work_id = dw.daily_work_id
         JOIN public.user u ON u.user_id = dw.user_id
         JOIN public.stage s ON s.stage_id = sd.stage_id
         JOIN public.task t ON t.task_id = s.task_id
         JOIN public.project p ON p.project_id = t.project_id
         JOIN public.project_manager pm ON pm.project_id = p.project_id
         JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id
group by u.user_id_number,
         st.stage_type_name,
         dw.daily_work_date,
         pm.user_id;

CREATE MATERIALIZED VIEW collection_user_state_sum_request_pm AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       u.user_id_number,
       st.stage_type_name,
       dw.daily_work_date,
       pm.user_id
FROM public.daily_work dw
         JOIN public.stage_daily sd ON sd.daily_work_id = dw.daily_work_id
         JOIN public.user u ON u.user_id = dw.user_id
         JOIN public.stage s ON s.stage_id = sd.stage_id
         JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id
         JOIN public.task t ON t.task_id = s.task_id
         JOIN public.project p ON p.project_id = t.project_id
         JOIN public.project_manager pm ON pm.project_id = p.project_id
         JOIN public.request r ON r.request_id = t.request_id
group by u.user_id_number,
         st.stage_type_name,
         dw.daily_work_date,
         pm.user_id;

CREATE MATERIALIZED VIEW collection_user_state_sum_project_user AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       u.user_id_number,
       st.stage_type_name,
       dw.daily_work_date,
       pm.user_id
FROM public.daily_work dw
         JOIN public.stage_daily sd ON sd.daily_work_id = dw.daily_work_id
         JOIN public.user u ON u.user_id = dw.user_id
         JOIN public.stage s ON s.stage_id = sd.stage_id
         JOIN public.task t ON t.task_id = s.task_id
         JOIN public.project p ON p.project_id = t.project_id
         JOIN public.project_manager pm ON pm.project_id = p.project_id
         JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id
group by u.user_id_number,
         st.stage_type_name,
         dw.daily_work_date,
         pm.user_id;

CREATE MATERIALIZED VIEW collection_user_state_sum_request_user AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       u.user_id_number,
       st.stage_type_name,
       dw.daily_work_date
FROM public.daily_work dw
         JOIN public.stage_daily sd ON sd.daily_work_id = dw.daily_work_id
         JOIN public.user u ON u.user_id = dw.user_id
         JOIN public.stage s ON s.stage_id = sd.stage_id
         JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id
         JOIN public.task t ON t.task_id = s.task_id
         JOIN public.request r ON r.request_id = t.request_id
group by u.user_id_number,
         st.stage_type_name,
         dw.daily_work_date;