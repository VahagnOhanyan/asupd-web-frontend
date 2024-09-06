CREATE VIEW view_timesheet_view AS
SELECT *
FROM crosstab(
             'SELECT s.stage_id, t.task_number, st.stage_type_name, ''Загр. врем. отключена'', u.user_id_number, dw.daily_work_date, dw.day_num, sum(dw.daily_intensity) FROM
             public.stage s
             join public.task t on t.task_id = s.task_id
             join public.stage_type st on st.stage_type_id = s.stage_type_id
             join public.stage_daily sd on sd.stage_id = s.stage_id
             join public.daily_work dw on dw.daily_work_id = sd.daily_work_id
             join public.user u on u.user_id = dw.user_id
             GROUP BY t.task_number, s.stage_id, st.stage_type_name, u.user_id_number, dw.daily_work_date, dw.day_num
             ORDER BY t.task_number, s.stage_id',
             'SELECT d from generate_series(1,31) d')
         AS (stage_id integer, task_number text, stage_type_name text, stage_note text, user_id_number text, daily_work_date text, day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric,
             day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric,
             day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric,
             day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric,
             day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric,
             day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)