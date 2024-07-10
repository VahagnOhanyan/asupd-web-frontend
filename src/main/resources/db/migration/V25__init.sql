CREATE VIEW my_timesheet_detailed_super_user AS
SELECT *
FROM crosstab(
             'SELECT u.user_id_number, u.user_fullname, s.site_name, '
                 'ur.user_role_name, ''percentage'', ''Итого'', ''В'',''НО'',''МП'', to_char(dw.daily_work_date,''yyyy-MM'') as daily_work_date, ' ||
             'dw.day_num, '
                 'sum(dw.daily_intensity)
                 FROM
                 public.user u
                 join public.user_info ui on ui.user_info_id = u.user_info_id
                 join public.user_role ur on ur.user_role_id = ui.user_role_id
                 left join public.site s on s.site_id = u.site_id
                 left join public.daily_work dw on u.user_id = dw.user_id
                 where u.user_id_number  != ''1''
                 GROUP BY u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name, daily_work_date, dw.day_num
                 ORDER BY u.user_fullname, daily_work_date',
             'SELECT d from generate_series(1,31) d')
         AS (user_id_number text, user_fullname text, site_name text, user_role_name text, percentage text, Итого text,
             В text, НО text, МП text, daily_work_date text,
             day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric,
             day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric,
             day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric,
             day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric,
             day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric,
             day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric);