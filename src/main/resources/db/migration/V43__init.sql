CREATE OR REPLACE FUNCTION get_tasks_by_user_id(curr_user_id INT)
    RETURNS TABLE (
                      id INT,  -- new sequential id column
                      task_id INT,
                      customer_name TEXT,
                      contract_number TEXT,
                      project_name TEXT,
                      request_number TEXT,
                      tech_act_number TEXT,
                      task_number TEXT,
                      task_name TEXT,
                      task_income_date DATE,
                      intensity NUMERIC,
                      outsource NUMERIC,
                      start_date DATE,
                      end_date DATE,
                      task_pa_intensity NUMERIC,
                      task_tz_intensity NUMERIC,
                      task_uom_name TEXT,
                      task_unit_plan NUMERIC,
                      task_unit_fact NUMERIC,
                      task_out BOOLEAN,
                      status_name TEXT,
                      has_ind_plan BOOLEAN
                  ) AS $$
BEGIN
    RETURN QUERY
        SELECT
                    ROW_NUMBER() OVER (ORDER BY cr.customer_name, c.contract_number, p.project_name, t.task_number)::integer AS id,
                    t.task_id AS task_id,
                    cr.customer_name AS customer_name,
                    c.contract_number AS contract_number,
                    p.project_name AS project_name,
                    r.request_number AS request_number,
                    ta.tech_act_number AS tech_act_number,
                    t.task_number AS task_number,
                    t.task_name AS task_name,
                    t.task_income_date AS task_income_date,
                    SUM(dw.daily_intensity) AS intensity,
                    CASE
                        WHEN t.task_out = false THEN 0
                        ELSE t.task_pa_intensity
                        END AS outsource,
                    MIN(dw.daily_work_date) AS start_date,
                    MAX(dw.daily_work_date) AS end_date,
                    t.task_pa_intensity AS task_pa_intensity,
                    t.task_tz_intensity AS task_tz_intensity,
                    tu.task_uom_name AS task_uom_name,
                    t.task_unit_plan AS task_unit_plan,
                    t.task_unit_fact AS task_unit_fact,
                    t.task_out AS task_out,
                    s.status_name AS status_name,
                    t.has_ind_plan AS has_ind_plan
        FROM public.task t
                 JOIN public.project p ON p.project_id = t.project_id
                 LEFT JOIN public.request r ON r.request_id = t.request_id
                 JOIN public.customer cr ON cr.customer_id = p.customer_id
                 JOIN public.contract_project cp ON cp.project_id = p.project_id
                 JOIN public.contract c ON c.contract_id = cp.contract_id
                 JOIN public.status s ON s.status_id = t.status_id
                 LEFT JOIN public.stage st ON st.task_id = t.task_id
                 LEFT JOIN public.stage_daily sd ON sd.stage_id = st.stage_id
                 LEFT JOIN public.daily_work dw ON sd.daily_work_id = dw.daily_work_id
                 LEFT JOIN public.project_manager pm ON pm.project_id = p.project_id
                 LEFT JOIN public.task_executor te ON te.task_id = t.task_id
                 LEFT JOIN public.task_uom tu ON tu.task_uom_id = t.task_uom_id
                 LEFT JOIN public.tech_act ta ON ta.tech_act_id = t.tech_act_id
                 LEFT JOIN public.user_subordination us ON us.user_sub_id = te.user_id
        WHERE
            us.user_id = curr_user_id
           OR pm.user_id = curr_user_id
           OR te.user_id = curr_user_id
           OR t.user_id = curr_user_id
        GROUP BY
            t.task_id,
            cr.customer_name,
            c.contract_number,
            p.project_name,
            r.request_number,
            ta.tech_act_number,
            t.task_number,
            t.task_name,
            t.task_income_date,
            t.task_pa_intensity,
            t.task_tz_intensity,
            tu.task_uom_name,
            t.task_unit_plan,
            t.task_unit_fact,
            t.task_out,
            s.status_name,
            t.has_ind_plan
        ORDER BY
            cr.customer_name,
            c.contract_number,
            p.project_name,
            t.task_number;
END;
$$ LANGUAGE plpgsql;
