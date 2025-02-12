CREATE MATERIALIZED VIEW task_intensity AS
SELECT row_number() OVER ()    AS id,
       t.task_id,
       st.stage_type_name,
       sum(dw.daily_intensity) AS total_intensity,
       dw.daily_work_date
FROM daily_work dw
         JOIN stage_daily sd ON dw.daily_work_id = sd.daily_work_id
         JOIN stage s ON sd.stage_id = s.stage_id
         JOIN public.stage_type st on st.stage_type_id = s.stage_type_id
         JOIN task t ON s.task_id = t.task_id
WHERE dw.daily_intensity <> 0::numeric
GROUP BY t.task_id,st.stage_type_name, dw.daily_work_date
ORDER BY t.task_id


