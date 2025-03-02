CREATE OR REPLACE FUNCTION refresh_materialized_views_ls()
    RETURNS VOID AS
$$
BEGIN
    -- Drop existing materialized views (to handle dynamic date filters)
    DROP MATERIALIZED VIEW IF EXISTS resource_report_contract_customer_ls;
    DROP MATERIALIZED VIEW IF EXISTS resource_report_project_ls;
    DROP MATERIALIZED VIEW IF EXISTS resource_report_request_ls;
    DROP MATERIALIZED VIEW IF EXISTS collection_work_book_task_ls;
    DROP MATERIALIZED VIEW IF EXISTS collection_work_book_sum_intensity_ls;
    DROP MATERIALIZED VIEW IF EXISTS collection_user_state_users_ls;

    -- Recreate Materialized View for Past Dates
    EXECUTE '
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
     ON us.user_sub_id = u.user_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
GROUP BY c.contract_number,
         cr.customer_name,
         dw.daily_work_date,
         us.user_id,
         u.user_id
ORDER BY c.contract_number,
         cr.customer_name,
         dw.daily_work_date;';


    EXECUTE '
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
     ON us.user_sub_id = u.user_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
GROUP BY cr.customer_name,
         c.contract_number,
         p.project_name,
         p.project_id,
         dw.daily_work_date,
         us.user_id,
         u.user_id
ORDER BY cr.customer_name,
         c.contract_number;';


    EXECUTE '
CREATE MATERIALIZED VIEW resource_report_request_ls AS
SELECT row_number() over () as id,
       cr.customer_name,
       c.contract_number,
       r.request_number,
       r.request_id,
       CASE
            WHEN r.request_number ~ E''^\\d+$'' THEN CAST(r.request_number AS INTEGER)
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
     ON us.user_sub_id = u.user_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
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
         r.request_number;';


    EXECUTE '
    CREATE MATERIALIZED VIEW collection_user_state_users_ls AS
    SELECT DISTINCT row_number() over () as id,
                    u.user_id_number,
                    u.user_fullname,
                    dw.daily_work_date,
                    u.user_id,
                    us.user_id           as us_user_id
    FROM public.user u
             LEFT JOIN public.user_subordination us ON us.user_sub_id = u.user_id
             JOIN daily_work dw ON dw.user_id = u.user_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
    ORDER BY u.user_fullname;';


    EXECUTE '
    CREATE MATERIALIZED VIEW collection_work_book_sum_intensity_ls AS
    SELECT row_number() over ()    as id,
           SUM(dw.daily_intensity) AS total_intensity,
           t.task_number,
           st.stage_type_name,
           dw.daily_work_date,
           u.user_id,
           us.user_id              as us_user_id
    FROM public.daily_work dw
             JOIN
         public.user u
         ON u.user_id = dw.user_id
             JOIN
         public.stage_daily sd
         ON sd.daily_work_id = dw.daily_work_id
             JOIN
         public.stage s
         ON s.stage_id = sd.stage_id
             JOIN
         public.stage_type st
         ON st.stage_type_id = s.stage_type_id
             JOIN
         public.task t
         ON t.task_id = s.task_id
             LEFT JOIN public.user_subordination us
                       ON us.user_sub_id = u.user_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
    GROUP BY t.task_number,
             st.stage_type_name,
             dw.daily_work_date,
             u.user_id,
             us.user_id;';


    EXECUTE '
    CREATE MATERIALIZED VIEW collection_work_book_task_ls AS
    SELECT row_number() over () as id,
           cr.customer_name,
           r.request_number,
           ta.tech_act_number,
           t.task_number,
           t.task_pa_intensity,
           t.task_tz_intensity,
           tu.task_uom_name,
           t.task_unit_plan,
           t.task_unit_fact,
           ss.status_name,
           t.task_out,
           p.project_name,
           ct.contract_number,
           dw.daily_work_date,
           u.user_id,
           us.user_id           as us_user_id
    FROM public.task t
             JOIN
         public.stage s
         ON s.task_id = t.task_id
             LEFT JOIN
         public.tech_act ta
         ON ta.tech_act_id = t.tech_act_id
             LEFT JOIN
         public.task_uom tu
         ON tu.task_uom_id = t.task_uom_id
             JOIN
         public.project p
         ON p.project_id = t.project_id
             JOIN
         public.contract_project cp
         ON cp.project_id = p.project_id
             JOIN
         public.contract ct
         ON ct.contract_id = cp.contract_id
             JOIN
         public.status ss
         ON ss.status_id = t.status_id
             JOIN
         public.stage_daily sd
         ON sd.stage_id = s.stage_id
             JOIN
         public.daily_work dw
         ON dw.daily_work_id = sd.daily_work_id
             LEFT JOIN
         public.request r
         ON r.request_id = t.request_id
             JOIN
         public.customer cr
         ON cr.customer_id = ct.customer_id
             JOIN
         public.user u
         ON u.user_id = dw.user_id
             LEFT JOIN
         public.user_subordination us
         ON us.user_sub_id = u.user_id ' ||
            'WHERE dw.daily_work_date < CURRENT_DATE
    GROUP BY cr.customer_name,
             r.request_number,
             ta.tech_act_number,
             t.task_number,
             t.task_pa_intensity,
             t.task_tz_intensity,
             tu.task_uom_name,
             t.task_unit_plan,
             t.task_unit_fact,
             ss.status_name,
             t.task_out,
             p.project_name,
             ct.contract_number,
             dw.daily_work_date,
             u.user_id,
             us.user_id
    HAVING COUNT(t.task_id) >= 1
    ORDER BY t.task_number;';
    EXECUTE '
    CREATE INDEX IF NOT EXISTS idx_rrcc_ls_date_user ON public.resource_report_contract_customer_ls (daily_work_date, user_id);
    CREATE INDEX IF NOT EXISTS idx_rrcc_ls_date_user_us ON public.resource_report_contract_customer_ls (daily_work_date, user_id_us);
    create unique index if not exists resource_report_contract_customer_ls_id_index on public.resource_report_contract_customer_ls (id);

    CREATE INDEX IF NOT EXISTS idx_rrp_ls_date_user ON public.resource_report_project_ls (daily_work_date, user_id);
    CREATE INDEX IF NOT EXISTS idx_rrp_ls_date_user_us ON public.resource_report_project_ls (daily_work_date, user_id_us);
    create unique index if not exists resource_report_project_ls_id_index on public.resource_report_project_ls (id);

    CREATE INDEX IF NOT EXISTS idx_rrr_ls_date_user ON public.resource_report_request_ls (daily_work_date, user_id);
    CREATE INDEX IF NOT EXISTS idx_rrr_ls_date_user_us ON public.resource_report_request_ls (daily_work_date, user_id_us);
    create unique index if not exists resource_report_request_ls_id_index on public.resource_report_request_ls (id);

    CREATE INDEX IF NOT EXISTS idx_cwbtl_contract_date_user ON public.collection_work_book_task_ls (contract_number, daily_work_date, user_id);
    CREATE INDEX IF NOT EXISTS idx_cwbtl_contract_date_user_us ON public.collection_work_book_task_ls (contract_number, daily_work_date, us_user_id);
    create unique index if not exists collection_work_book_task_ls_id_index on public.collection_work_book_task_ls (id);

    CREATE INDEX IF NOT EXISTS idx_cwbsils_task_stage_us_date ON public.collection_work_book_sum_intensity_ls (task_number, stage_type_name, us_user_id, daily_work_date);
    CREATE INDEX IF NOT EXISTS idx_cwbsils_task_stage_user_date ON public.collection_work_book_sum_intensity_ls (task_number, stage_type_name, user_id, daily_work_date);
    create unique index if not exists collection_work_book_sum_intensity_ls_id_index on public.collection_work_book_sum_intensity_ls (id);

    CREATE INDEX IF NOT EXISTS idx_cusls_date_usuid ON public.collection_user_state_users_ls (daily_work_date, us_user_id);
    CREATE INDEX IF NOT EXISTS idx_cusls_date_user ON public.collection_user_state_users_ls (daily_work_date, user_id);
    create unique index if not exists collection_user_state_users_ls_id_index on public.collection_user_state_users_ls (id);';
END;
$$ LANGUAGE plpgsql;

SELECT refresh_materialized_views_ls();

CREATE VIEW resource_report_contract_customer_latest_ls AS
SELECT row_number() over () as id,
       c.contract_number,
       cr.customer_name,
       dw.daily_work_date,
       u.user_id,
       us.user_id           as user_id_us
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


CREATE VIEW resource_report_project_latest_ls AS
SELECT row_number() over () as id,
       cr.customer_name,
       c.contract_number,
       p.project_name,
       p.project_id,
       dw.daily_work_date,
       u.user_id,
       us.user_id           as user_id_us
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


CREATE VIEW resource_report_request_latest_ls AS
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
       us.user_id           as user_id_us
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


CREATE VIEW collection_user_state_users_latest_ls AS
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

CREATE VIEW collection_work_book_sum_intensity_latest_ls AS
SELECT row_number() over ()    as id,
       SUM(dw.daily_intensity) AS total_intensity,
       t.task_number,
       st.stage_type_name,
       dw.daily_work_date,
       u.user_id,
       us.user_id              as us_user_id
FROM public.daily_work dw
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         JOIN
     public.stage_daily sd
     ON sd.daily_work_id = dw.daily_work_id
         JOIN
     public.stage s
     ON s.stage_id = sd.stage_id
         JOIN
     public.stage_type st
     ON st.stage_type_id = s.stage_type_id
         JOIN
     public.task t
     ON t.task_id = s.task_id
         LEFT JOIN public.user_subordination us
                   ON us.user_sub_id = u.user_id
GROUP BY t.task_number,
         st.stage_type_name,
         dw.daily_work_date,
         u.user_id,
         us.user_id;

CREATE VIEW collection_work_book_task_latest_ls AS
SELECT row_number() over () as id,
       cr.customer_name,
       r.request_number,
       ta.tech_act_number,
       t.task_number,
       t.task_pa_intensity,
       t.task_tz_intensity,
       tu.task_uom_name,
       t.task_unit_plan,
       t.task_unit_fact,
       ss.status_name,
       t.task_out,
       p.project_name,
       ct.contract_number,
       dw.daily_work_date,
       u.user_id,
       us.user_id           as us_user_id
FROM public.task t
         JOIN
     public.stage s
     ON s.task_id = t.task_id
         LEFT JOIN
     public.tech_act ta
     ON ta.tech_act_id = t.tech_act_id
         LEFT JOIN
     public.task_uom tu
     ON tu.task_uom_id = t.task_uom_id
         JOIN
     public.project p
     ON p.project_id = t.project_id
         JOIN
     public.contract_project cp
     ON cp.project_id = p.project_id
         JOIN
     public.contract ct
     ON ct.contract_id = cp.contract_id
         JOIN
     public.status ss
     ON ss.status_id = t.status_id
         JOIN
     public.stage_daily sd
     ON sd.stage_id = s.stage_id
         JOIN
     public.daily_work dw
     ON dw.daily_work_id = sd.daily_work_id
         LEFT JOIN
     public.request r
     ON r.request_id = t.request_id
         JOIN
     public.customer cr
     ON cr.customer_id = ct.customer_id
         JOIN
     public.user u
     ON u.user_id = dw.user_id
         LEFT JOIN
     public.user_subordination us
     ON us.user_sub_id = u.user_id
GROUP BY cr.customer_name,
         r.request_number,
         ta.tech_act_number,
         t.task_number,
         t.task_pa_intensity,
         t.task_tz_intensity,
         tu.task_uom_name,
         t.task_unit_plan,
         t.task_unit_fact,
         ss.status_name,
         t.task_out,
         p.project_name,
         ct.contract_number,
         dw.daily_work_date,
         u.user_id,
         us.user_id
HAVING COUNT(t.task_id) >= 1
ORDER BY t.task_number;












