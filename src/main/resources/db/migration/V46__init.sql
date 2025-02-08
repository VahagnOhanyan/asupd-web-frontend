CREATE MATERIALIZED VIEW task_work_dates AS
SELECT row_number() over () as id,
       dw.daily_work_date,
       t.task_id
FROM daily_work dw
         JOIN stage_daily sd ON dw.daily_work_id = sd.daily_work_id
         JOIN stage s ON sd.stage_id = s.stage_id
         join task t on s.task_id = t.task_id
WHERE dw.daily_intensity <> 0
GROUP by dw.daily_work_date, t.task_id
ORDER BY dw.daily_work_date;