-- 1. Drop the old materialized view (if you are OK with deleting its data)
DROP MATERIALIZED VIEW IF EXISTS task_intensity;

-- 2. Recreate it with the new query
CREATE MATERIALIZED VIEW task_intensity AS
SELECT
            row_number() OVER ()       AS id,
            t.task_id,
            st.stage_type_name,
            sum(dw.daily_intensity)    AS total_intensity,
            dw.daily_work_date,
            dw.user_id
FROM daily_work dw
         JOIN stage_daily sd ON dw.daily_work_id = sd.daily_work_id
         JOIN stage s ON sd.stage_id = s.stage_id
         JOIN public.stage_type st ON st.stage_type_id = s.stage_type_id
         JOIN task t ON s.task_id = t.task_id
GROUP BY
    t.task_id,
    st.stage_type_name,
    dw.daily_work_date,
    dw.user_id
ORDER BY t.task_id;